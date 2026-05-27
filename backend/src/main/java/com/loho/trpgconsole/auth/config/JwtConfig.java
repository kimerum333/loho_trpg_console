package com.loho.trpgconsole.auth.config;

import java.security.GeneralSecurityException;
import java.security.KeyFactory;
import java.security.KeyPair;
import java.security.KeyPairGenerator;
import java.security.interfaces.RSAPrivateKey;
import java.security.interfaces.RSAPublicKey;
import java.security.spec.PKCS8EncodedKeySpec;
import java.security.spec.X509EncodedKeySpec;
import java.util.Base64;
import java.util.UUID;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.security.oauth2.jwt.NimbusJwtEncoder;

import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.source.ImmutableJWKSet;

@Configuration
public class JwtConfig {

    @Bean
    RsaKeyPair accessTokenKeyPair(AuthProperties authProperties) {
        if (hasConfiguredKeyPair(authProperties)) {
            return parseConfiguredKeyPair(authProperties);
        }
        return generateEphemeralKeyPair();
    }

    @Bean
    JwtEncoder jwtEncoder(RsaKeyPair keyPair) {
        RSAKey rsaKey = new RSAKey.Builder(keyPair.publicKey())
                .privateKey(keyPair.privateKey())
                .keyID(UUID.randomUUID().toString())
                .build();
        return new NimbusJwtEncoder(new ImmutableJWKSet<>(new JWKSet(rsaKey)));
    }

    @Bean
    JwtDecoder jwtDecoder(RsaKeyPair keyPair) {
        return NimbusJwtDecoder
                .withPublicKey(keyPair.publicKey())
                .signatureAlgorithm(SignatureAlgorithm.RS256)
                .build();
    }

    private boolean hasConfiguredKeyPair(AuthProperties authProperties) {
        return hasText(authProperties.accessTokenPrivateKey())
                && hasText(authProperties.accessTokenPublicKey());
    }

    private RsaKeyPair parseConfiguredKeyPair(AuthProperties authProperties) {
        try {
            KeyFactory keyFactory = KeyFactory.getInstance("RSA");
            RSAPrivateKey privateKey = (RSAPrivateKey) keyFactory.generatePrivate(
                    new PKCS8EncodedKeySpec(decodeKey(authProperties.accessTokenPrivateKey()))
            );
            RSAPublicKey publicKey = (RSAPublicKey) keyFactory.generatePublic(
                    new X509EncodedKeySpec(decodeKey(authProperties.accessTokenPublicKey()))
            );
            return new RsaKeyPair(privateKey, publicKey);
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Invalid RSA access token key pair", exception);
        }
    }

    private RsaKeyPair generateEphemeralKeyPair() {
        try {
            KeyPairGenerator generator = KeyPairGenerator.getInstance("RSA");
            generator.initialize(2048);
            KeyPair keyPair = generator.generateKeyPair();
            return new RsaKeyPair((RSAPrivateKey) keyPair.getPrivate(), (RSAPublicKey) keyPair.getPublic());
        } catch (GeneralSecurityException exception) {
            throw new IllegalStateException("Failed to generate RSA access token key pair", exception);
        }
    }

    private byte[] decodeKey(String key) {
        return Base64.getDecoder().decode(stripPemArmor(key));
    }

    private String stripPemArmor(String key) {
        return key
                .replace("-----BEGIN PRIVATE KEY-----", "")
                .replace("-----END PRIVATE KEY-----", "")
                .replace("-----BEGIN PUBLIC KEY-----", "")
                .replace("-----END PUBLIC KEY-----", "")
                .replaceAll("\\s", "");
    }

    private boolean hasText(String value) {
        return value != null && !value.isBlank();
    }

    public record RsaKeyPair(RSAPrivateKey privateKey, RSAPublicKey publicKey) {
    }
}

