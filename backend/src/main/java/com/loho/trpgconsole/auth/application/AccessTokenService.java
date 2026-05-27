package com.loho.trpgconsole.auth.application;

import java.time.Instant;
import java.util.UUID;

import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.loho.trpgconsole.auth.config.AuthProperties;
import com.loho.trpgconsole.member.domain.Member;

@Service
public class AccessTokenService {

    private final JwtEncoder jwtEncoder;
    private final AuthProperties authProperties;

    public AccessTokenService(JwtEncoder jwtEncoder, AuthProperties authProperties) {
        this.jwtEncoder = jwtEncoder;
        this.authProperties = authProperties;
    }

    public IssuedAccessToken issue(Member member) {
        Instant now = Instant.now();
        Instant expiresAt = now.plus(authProperties.accessTokenTtl());

        JwtClaimsSet claims = JwtClaimsSet.builder()
                .issuer("loho-trpg-console")
                .issuedAt(now)
                .expiresAt(expiresAt)
                .subject(member.getId().toString())
                .claim("email", member.getEmail())
                .claim("role", member.getRole().name())
                .claim("status", member.getStatus().name())
                .build();

        JwsHeader header = JwsHeader.with(SignatureAlgorithm.RS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
        return new IssuedAccessToken(token, authProperties.accessTokenTtl().toSeconds(), member.getId());
    }

    public record IssuedAccessToken(String token, long expiresInSeconds, UUID memberId) {
    }
}
