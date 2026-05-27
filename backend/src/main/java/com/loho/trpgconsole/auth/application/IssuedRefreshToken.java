package com.loho.trpgconsole.auth.application;

import java.time.Instant;

import com.loho.trpgconsole.auth.domain.RefreshToken;

public record IssuedRefreshToken(
        RefreshToken entity,
        String plainToken,
        Instant expiresAt
) {
}

