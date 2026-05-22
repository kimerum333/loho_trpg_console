package com.lohocms.auth.application;

import java.time.Instant;

import com.lohocms.auth.domain.RefreshToken;

public record IssuedRefreshToken(
        RefreshToken entity,
        String plainToken,
        Instant expiresAt
) {
}

