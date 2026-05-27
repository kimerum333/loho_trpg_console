package com.loho.trpgconsole.auth.presentation;

import java.time.Duration;
import java.util.Arrays;
import java.util.Optional;
import java.util.UUID;

import com.loho.trpgconsole.auth.application.AuthService;
import com.loho.trpgconsole.auth.application.AuthSession;
import com.loho.trpgconsole.auth.config.AuthProperties;
import com.loho.trpgconsole.common.exception.UnauthorizedException;
import com.loho.trpgconsole.member.presentation.MemberResponse;

import jakarta.servlet.http.Cookie;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

import org.springframework.http.HttpHeaders;
import org.springframework.http.ResponseCookie;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final AuthService authService;
    private final AuthProperties authProperties;

    public AuthController(AuthService authService, AuthProperties authProperties) {
        this.authService = authService;
        this.authProperties = authProperties;
    }

    @PostMapping("/register")
    public ResponseEntity<AuthResponse> register(@Valid @RequestBody RegisterRequest request) {
        AuthSession session = authService.register(request.email(), request.displayName(), request.password());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie(session).toString())
                .body(AuthResponse.from(session));
    }

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthSession session = authService.login(request.email(), request.password());
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie(session).toString())
                .body(AuthResponse.from(session));
    }

    @PostMapping("/refresh")
    public ResponseEntity<AuthResponse> refresh(HttpServletRequest request) {
        String refreshToken = readRefreshCookie(request)
                .orElseThrow(() -> new UnauthorizedException("refresh token is required"));
        AuthSession session = authService.refresh(refreshToken);
        return ResponseEntity.ok()
                .header(HttpHeaders.SET_COOKIE, refreshCookie(session).toString())
                .body(AuthResponse.from(session));
    }

    @PostMapping("/logout")
    public ResponseEntity<Void> logout(HttpServletRequest request) {
        readRefreshCookie(request).ifPresent(authService::logout);
        return ResponseEntity.noContent()
                .header(HttpHeaders.SET_COOKIE, clearRefreshCookie().toString())
                .build();
    }

    @GetMapping("/me")
    public MemberResponse me(@AuthenticationPrincipal Jwt jwt) {
        UUID memberId = UUID.fromString(jwt.getSubject());
        return MemberResponse.from(authService.getCurrentMember(memberId));
    }

    private ResponseCookie refreshCookie(AuthSession session) {
        return ResponseCookie.from(authProperties.refreshTokenCookieName(), session.refreshToken().plainToken())
                .httpOnly(true)
                .secure(authProperties.refreshTokenCookieSecure())
                .sameSite("Lax")
                .path("/api/auth")
                .maxAge(authProperties.refreshTokenTtl())
                .build();
    }

    private ResponseCookie clearRefreshCookie() {
        return ResponseCookie.from(authProperties.refreshTokenCookieName(), "")
                .httpOnly(true)
                .secure(authProperties.refreshTokenCookieSecure())
                .sameSite("Lax")
                .path("/api/auth")
                .maxAge(Duration.ZERO)
                .build();
    }

    private Optional<String> readRefreshCookie(HttpServletRequest request) {
        if (request.getCookies() == null) {
            return Optional.empty();
        }
        return Arrays.stream(request.getCookies())
                .filter(cookie -> authProperties.refreshTokenCookieName().equals(cookie.getName()))
                .map(Cookie::getValue)
                .findFirst();
    }
}

