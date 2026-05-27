package com.loho.trpgconsole.auth.application;

import java.util.Locale;
import java.util.UUID;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.loho.trpgconsole.auth.domain.AuthCredential;
import com.loho.trpgconsole.auth.domain.AuthCredentialRepository;
import com.loho.trpgconsole.common.exception.UnauthorizedException;
import com.loho.trpgconsole.member.application.MemberService;
import com.loho.trpgconsole.member.domain.Member;
import com.loho.trpgconsole.member.domain.MemberStatus;

@Service
public class AuthService {

    private final MemberService memberService;
    private final AuthCredentialRepository credentialRepository;
    private final PasswordEncoder passwordEncoder;
    private final AccessTokenService accessTokenService;
    private final RefreshTokenService refreshTokenService;

    public AuthService(
            MemberService memberService,
            AuthCredentialRepository credentialRepository,
            PasswordEncoder passwordEncoder,
            AccessTokenService accessTokenService,
            RefreshTokenService refreshTokenService
    ) {
        this.memberService = memberService;
        this.credentialRepository = credentialRepository;
        this.passwordEncoder = passwordEncoder;
        this.accessTokenService = accessTokenService;
        this.refreshTokenService = refreshTokenService;
    }

    @Transactional
    public AuthSession register(String email, String displayName, String password) {
        Member member = memberService.registerPlayer(normalizeEmail(email), displayName);
        AuthCredential credential = AuthCredential.create(member, passwordEncoder.encode(password));
        credentialRepository.save(credential);
        return issueSession(member);
    }

    @Transactional
    public AuthSession login(String email, String password) {
        AuthCredential credential = credentialRepository.findByMemberEmail(normalizeEmail(email))
                .orElseThrow(() -> new UnauthorizedException("invalid email or password"));

        if (!passwordEncoder.matches(password, credential.getPasswordHash())) {
            throw new UnauthorizedException("invalid email or password");
        }

        Member member = credential.getMember();
        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new UnauthorizedException("member is not active");
        }

        return issueSession(member);
    }

    @Transactional
    public AuthSession refresh(String plainRefreshToken) {
        IssuedRefreshToken refreshToken = refreshTokenService.rotate(plainRefreshToken);
        return issueSession(refreshToken);
    }

    @Transactional
    public void logout(String plainRefreshToken) {
        refreshTokenService.revoke(plainRefreshToken);
    }

    @Transactional(readOnly = true)
    public Member getCurrentMember(UUID memberId) {
        Member member = memberService.getMember(memberId);
        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new UnauthorizedException("member is not active");
        }
        return member;
    }

    private AuthSession issueSession(Member member) {
        IssuedRefreshToken refreshToken = refreshTokenService.issueNewFamily(member);
        return issueSession(refreshToken);
    }

    private AuthSession issueSession(IssuedRefreshToken refreshToken) {
        Member member = refreshToken.entity().getMember();
        AccessTokenService.IssuedAccessToken accessToken = accessTokenService.issue(member);
        return new AuthSession(accessToken, refreshToken, member);
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}
