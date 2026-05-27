package com.loho.trpgconsole.auth.config;

import java.time.Duration;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "loho.auth")
public record AuthProperties(
        String accessTokenPrivateKey,
        String accessTokenPublicKey,
        Duration accessTokenTtl,
        Duration refreshTokenTtl,
        String refreshTokenCookieName,
        boolean refreshTokenCookieSecure
) {
}
