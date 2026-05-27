package com.loho.trpgconsole.auth.application;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.security.SecureRandom;
import java.time.Instant;
import java.util.Base64;
import java.util.HexFormat;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.loho.trpgconsole.auth.config.AuthProperties;
import com.loho.trpgconsole.auth.domain.RefreshToken;
import com.loho.trpgconsole.auth.domain.RefreshTokenRepository;
import com.loho.trpgconsole.auth.domain.RefreshTokenStatus;
import com.loho.trpgconsole.common.exception.UnauthorizedException;
import com.loho.trpgconsole.member.domain.Member;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final RefreshTokenRevocationService refreshTokenRevocationService;
    private final AuthProperties authProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(
            RefreshTokenRepository refreshTokenRepository,
            RefreshTokenRevocationService refreshTokenRevocationService,
            AuthProperties authProperties
    ) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.refreshTokenRevocationService = refreshTokenRevocationService;
        this.authProperties = authProperties;
    }

    @Transactional
    public IssuedRefreshToken issueNewFamily(Member member) {
        return issue(member, UUID.randomUUID());
    }

    @Transactional
    public IssuedRefreshToken rotate(String plainRefreshToken) {
        RefreshToken current = findByPlainToken(plainRefreshToken);
        Instant now = Instant.now();

        if (!current.isActiveAt(now)) {
            refreshTokenRevocationService.revokeActiveFamily(current.getFamilyId());
            throw new UnauthorizedException("refresh token is no longer valid");
        }

        IssuedRefreshToken next = issue(current.getMember(), current.getFamilyId());
        current.rotateTo(next.entity().getId());
        return next;
    }

    @Transactional
    public void revoke(String plainRefreshToken) {
        RefreshToken refreshToken = findByPlainToken(plainRefreshToken);
        refreshToken.revoke();
    }

    @Transactional
    public void revokeActiveTokensForMember(UUID memberId) {
        refreshTokenRepository.findAllByMemberIdAndStatus(memberId, RefreshTokenStatus.ACTIVE)
                .forEach(RefreshToken::revoke);
    }

    private IssuedRefreshToken issue(Member member, UUID familyId) {
        String plainToken = generatePlainToken();
        Instant expiresAt = Instant.now().plus(authProperties.refreshTokenTtl());
        RefreshToken refreshToken = RefreshToken.issue(member, hash(plainToken), familyId, expiresAt);
        RefreshToken saved = refreshTokenRepository.save(refreshToken);
        return new IssuedRefreshToken(saved, plainToken, expiresAt);
    }

    private RefreshToken findByPlainToken(String plainRefreshToken) {
        if (plainRefreshToken == null || plainRefreshToken.isBlank()) {
            throw new UnauthorizedException("refresh token is required");
        }
        return refreshTokenRepository.findByTokenHash(hash(plainRefreshToken))
                .orElseThrow(() -> new UnauthorizedException("refresh token is no longer valid"));
    }

    private String generatePlainToken() {
        byte[] bytes = new byte[48];
        secureRandom.nextBytes(bytes);
        return Base64.getUrlEncoder().withoutPadding().encodeToString(bytes);
    }

    private String hash(String plainToken) {
        try {
            byte[] digest = MessageDigest.getInstance("SHA-256")
                    .digest(plainToken.getBytes(StandardCharsets.UTF_8));
            return HexFormat.of().formatHex(digest);
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 algorithm is not available", exception);
        }
    }
}
