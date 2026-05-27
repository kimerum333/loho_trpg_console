package com.loho.trpgconsole.auth;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestConstructor;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.loho.trpgconsole.auth.presentation.AuthResponse;
import com.loho.trpgconsole.auth.presentation.LoginRequest;
import com.loho.trpgconsole.auth.presentation.RegisterRequest;
import com.loho.trpgconsole.member.presentation.MemberResponse;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class AuthApiIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    private final TestRestTemplate restTemplate;

    AuthApiIntegrationTest(TestRestTemplate restTemplate) {
        this.restTemplate = restTemplate;
        this.restTemplate.getRestTemplate().setRequestFactory(new HttpComponentsClientHttpRequestFactory());
    }

    @Test
    void registerCreatesMemberAndIssuesTokenPair() {
        ResponseEntity<AuthResponse> response = register("auth-register@example.com");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getFirst(HttpHeaders.SET_COOKIE)).contains("loho_refresh_token=");
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().tokenType()).isEqualTo("Bearer");
        assertThat(response.getBody().accessToken()).isNotBlank();
        assertThat(response.getBody().member().email()).isEqualTo("auth-register@example.com");
        assertThat(response.getBody().member().characterSlotLimit()).isEqualTo(4);
    }

    @Test
    void loginIssuesTokenPairForExistingCredential() {
        register("auth-login@example.com");

        ResponseEntity<AuthResponse> response = restTemplate.postForEntity(
                "/api/auth/login",
                new LoginRequest("auth-login@example.com", "password123"),
                AuthResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getHeaders().getFirst(HttpHeaders.SET_COOKIE)).contains("loho_refresh_token=");
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().accessToken()).isNotBlank();
    }

    @Test
    void meReturnsCurrentMemberFromBearerToken() {
        AuthResponse registered = register("auth-me@example.com").getBody();
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(registered.accessToken());

        ResponseEntity<MemberResponse> response = restTemplate.exchange(
                "/api/auth/me",
                HttpMethod.GET,
                new HttpEntity<>(headers),
                MemberResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().id()).isEqualTo(registered.member().id());
    }

    @Test
    void refreshRotatesRefreshTokenAndRejectsReusedTokenFamily() {
        ResponseEntity<AuthResponse> registered = register("auth-refresh@example.com");
        String firstCookie = cookiePair(registered);

        ResponseEntity<AuthResponse> refreshed = restTemplate.exchange(
                "/api/auth/refresh",
                HttpMethod.POST,
                new HttpEntity<>(cookieHeaders(firstCookie)),
                AuthResponse.class
        );

        assertThat(refreshed.getStatusCode()).isEqualTo(HttpStatus.OK);
        String secondCookie = cookiePair(refreshed);
        assertThat(secondCookie).isNotEqualTo(firstCookie);

        ResponseEntity<String> reused = restTemplate.exchange(
                "/api/auth/refresh",
                HttpMethod.POST,
                new HttpEntity<>(cookieHeaders(firstCookie)),
                String.class
        );

        assertThat(reused.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);

        ResponseEntity<String> revokedFamily = restTemplate.exchange(
                "/api/auth/refresh",
                HttpMethod.POST,
                new HttpEntity<>(cookieHeaders(secondCookie)),
                String.class
        );

        assertThat(revokedFamily.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void logoutRevokesRefreshToken() {
        ResponseEntity<AuthResponse> registered = register("auth-logout@example.com");
        String refreshCookie = cookiePair(registered);

        ResponseEntity<Void> logout = restTemplate.exchange(
                "/api/auth/logout",
                HttpMethod.POST,
                new HttpEntity<>(cookieHeaders(refreshCookie)),
                Void.class
        );

        assertThat(logout.getStatusCode()).isEqualTo(HttpStatus.NO_CONTENT);

        ResponseEntity<String> refresh = restTemplate.exchange(
                "/api/auth/refresh",
                HttpMethod.POST,
                new HttpEntity<>(cookieHeaders(refreshCookie)),
                String.class
        );

        assertThat(refresh.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    private ResponseEntity<AuthResponse> register(String email) {
        return restTemplate.postForEntity(
                "/api/auth/register",
                new RegisterRequest(email, "Auth Player", "password123"),
                AuthResponse.class
        );
    }

    private HttpHeaders cookieHeaders(String cookiePair) {
        HttpHeaders headers = new HttpHeaders();
        headers.add(HttpHeaders.COOKIE, cookiePair);
        return headers;
    }

    private String cookiePair(ResponseEntity<?> response) {
        String setCookie = response.getHeaders().getFirst(HttpHeaders.SET_COOKIE);
        assertThat(setCookie).isNotBlank();
        return setCookie.split(";", 2)[0];
    }
}
