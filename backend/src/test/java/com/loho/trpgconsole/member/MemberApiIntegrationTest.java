package com.loho.trpgconsole.member;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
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
import com.loho.trpgconsole.auth.presentation.RegisterRequest;
import com.loho.trpgconsole.member.presentation.MemberResponse;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class MemberApiIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    private final TestRestTemplate restTemplate;

    MemberApiIntegrationTest(TestRestTemplate restTemplate) {
        this.restTemplate = restTemplate;
    }

    @Test
    void getMemberRequiresAuthentication() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/members/" + UUID.randomUUID(),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void getMemberReturnsMemberById() {
        AuthResponse registered = register("lookup@example.com");
        HttpHeaders headers = bearerHeaders(registered.accessToken());

        ResponseEntity<MemberResponse> response = restTemplate.exchange(
                "/api/members/" + registered.member().id(),
                HttpMethod.GET,
                new HttpEntity<>(headers),
                MemberResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().id()).isEqualTo(registered.member().id());
        assertThat(response.getBody().email()).isEqualTo("lookup@example.com");
    }

    @Test
    void getMemberReturnsNotFoundForUnknownId() {
        AuthResponse registered = register("missing-lookup@example.com");
        HttpHeaders headers = bearerHeaders(registered.accessToken());

        ResponseEntity<String> response = restTemplate.exchange(
                "/api/members/" + UUID.randomUUID(),
                HttpMethod.GET,
                new HttpEntity<>(headers),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).contains("member not found");
    }

    private AuthResponse register(String email) {
        ResponseEntity<AuthResponse> response = restTemplate.postForEntity(
                "/api/auth/register",
                new RegisterRequest(email, "Lookup Player", "password123"),
                AuthResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        return response.getBody();
    }

    private HttpHeaders bearerHeaders(String accessToken) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(accessToken);
        return headers;
    }
}

