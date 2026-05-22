package com.lohocms.member;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestConstructor;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.lohocms.member.presentation.CreateMemberRequest;
import com.lohocms.member.presentation.MemberResponse;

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
    void registerPlayerCreatesActiveMemberWithDefaultCharacterSlots() {
        ResponseEntity<MemberResponse> response = restTemplate.postForEntity(
                "/api/members",
                new HttpEntity<>(new CreateMemberRequest("Player@Example.com", "Player One")),
                MemberResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getHeaders().getLocation()).isNotNull();
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().email()).isEqualTo("player@example.com");
        assertThat(response.getBody().displayName()).isEqualTo("Player One");
        assertThat(response.getBody().role().name()).isEqualTo("PLAYER");
        assertThat(response.getBody().status().name()).isEqualTo("ACTIVE");
        assertThat(response.getBody().characterSlotLimit()).isEqualTo(4);
    }

    @Test
    void getMemberReturnsMemberById() {
        MemberResponse created = restTemplate.postForObject(
                "/api/members",
                new CreateMemberRequest("lookup@example.com", "Lookup Player"),
                MemberResponse.class
        );

        ResponseEntity<MemberResponse> response = restTemplate.getForEntity(
                "/api/members/" + created.id(),
                MemberResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().id()).isEqualTo(created.id());
        assertThat(response.getBody().email()).isEqualTo("lookup@example.com");
    }

    @Test
    void registerPlayerRejectsDuplicateEmail() {
        CreateMemberRequest request = new CreateMemberRequest("duplicate@example.com", "Duplicate Player");

        restTemplate.postForEntity("/api/members", new HttpEntity<>(request), MemberResponse.class);
        ResponseEntity<String> response = restTemplate.postForEntity(
                "/api/members",
                new HttpEntity<>(request),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
        assertThat(response.getBody()).contains("email already exists");
    }

    @Test
    void getMemberReturnsNotFoundForUnknownId() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/members/" + UUID.randomUUID(),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.NOT_FOUND);
        assertThat(response.getBody()).contains("member not found");
    }
}

