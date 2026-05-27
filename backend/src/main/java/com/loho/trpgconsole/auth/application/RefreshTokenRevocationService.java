package com.loho.trpgconsole.auth.application;

import java.time.Instant;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import com.loho.trpgconsole.auth.domain.RefreshTokenRepository;
import com.loho.trpgconsole.auth.domain.RefreshTokenStatus;

@Service
public class RefreshTokenRevocationService {

    private final RefreshTokenRepository refreshTokenRepository;

    public RefreshTokenRevocationService(RefreshTokenRepository refreshTokenRepository) {
        this.refreshTokenRepository = refreshTokenRepository;
    }

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void revokeActiveFamily(UUID familyId) {
        refreshTokenRepository.revokeActiveFamily(
                familyId,
                RefreshTokenStatus.ACTIVE,
                RefreshTokenStatus.REVOKED,
                Instant.now()
        );
    }
}

