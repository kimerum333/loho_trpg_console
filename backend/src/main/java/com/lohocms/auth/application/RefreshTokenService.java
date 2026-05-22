package com.lohocms.auth.application;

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

import com.lohocms.auth.config.AuthProperties;
import com.lohocms.auth.domain.RefreshToken;
import com.lohocms.auth.domain.RefreshTokenRepository;
import com.lohocms.auth.domain.RefreshTokenStatus;
import com.lohocms.common.exception.UnauthorizedException;
import com.lohocms.member.domain.Member;

@Service
public class RefreshTokenService {

    private final RefreshTokenRepository refreshTokenRepository;
    private final AuthProperties authProperties;
    private final SecureRandom secureRandom = new SecureRandom();

    public RefreshTokenService(RefreshTokenRepository refreshTokenRepository, AuthProperties authProperties) {
        this.refreshTokenRepository = refreshTokenRepository;
        this.authProperties = authProperties;
    }

    @Transactional
    public IssuedRefreshToken issueNewFamily(Member member) {
        return issue(member, UUID.randomUUID());
    }

    @Transactional(noRollbackFor = UnauthorizedException.class)
    public IssuedRefreshToken rotate(String plainRefreshToken) {
        RefreshToken current = findByPlainToken(plainRefreshToken);
        Instant now = Instant.now();

        if (!current.isActiveAt(now)) {
            revokeFamily(current.getFamilyId());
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

    private void revokeFamily(UUID familyId) {
        refreshTokenRepository.revokeActiveFamily(
                familyId,
                RefreshTokenStatus.ACTIVE,
                RefreshTokenStatus.REVOKED,
                Instant.now()
        );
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
