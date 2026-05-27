package com.loho.trpgconsole.character;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.UUID;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.client.HttpComponentsClientHttpRequestFactory;
import org.springframework.test.context.TestConstructor;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.loho.trpgconsole.auth.presentation.AuthResponse;
import com.loho.trpgconsole.auth.presentation.RegisterRequest;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class CharacterMasterApiIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    private final TestRestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    CharacterMasterApiIntegrationTest(TestRestTemplate restTemplate, ObjectMapper objectMapper) {
        this.restTemplate = restTemplate;
        this.restTemplate.getRestTemplate().setRequestFactory(new HttpComponentsClientHttpRequestFactory());
        this.objectMapper = objectMapper;
    }

    @Test
    void masterEndpointsRequireAuthentication() {
        ResponseEntity<String> response = restTemplate.getForEntity(
                "/api/character-masters/races",
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void getRacesReturnsSeededRaceMasterData() throws Exception {
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/character-masters/races",
                HttpMethod.GET,
                new HttpEntity<>(bearerHeaders()),
                String.class
        );

        JsonNode races = objectMapper.readTree(response.getBody());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(races).hasSize(8);
        assertThat(races.get(0).get("code").asText()).isEqualTo("HUMAN");
        assertThat(races.get(4).get("code").asText()).isEqualTo("RITIAN");
        assertThat(races.get(7).get("code").asText()).isEqualTo("FOX_TAIL");
    }

    @Test
    void getClassesReturnsSeededClassMasterData() throws Exception {
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/character-masters/classes",
                HttpMethod.GET,
                new HttpEntity<>(bearerHeaders()),
                String.class
        );

        JsonNode classes = objectMapper.readTree(response.getBody());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(classes).hasSize(12);
        assertThat(classes.get(0).get("code").asText()).isEqualTo("GUARDIAN");
        assertThat(classes.get(0).get("archetype").asText()).isEqualTo("WARRIOR");
        assertThat(classes.get(11).get("code").asText()).isEqualTo("ENCHANTER");
        assertThat(classes.get(11).get("archetype").asText()).isEqualTo("MAGIC_ATTACKER");
    }

    @Test
    void getSubclassesReturnsSeededSubclassMasterData() throws Exception {
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/character-masters/subclasses",
                HttpMethod.GET,
                new HttpEntity<>(bearerHeaders()),
                String.class
        );

        JsonNode subclasses = objectMapper.readTree(response.getBody());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(subclasses).hasSize(112);
        assertThat(subclasses.get(0).get("code").asText()).isEqualTo("HOUSEKEEPER");
        assertThat(subclasses.get(0).get("name").asText()).isEqualTo("가정부");
        assertThat(subclasses.get(54).get("code").asText()).isEqualTo("SANDWICH_MAN");
        assertThat(subclasses.get(111).get("code").asText()).isEqualTo("HITMAN");
        assertThat(subclasses.get(111).get("name").asText()).isEqualTo("히트맨");
    }

    @Test
    void getCreedTagsReturnsSeededCreedTagMasterData() throws Exception {
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/character-masters/creed-tags",
                HttpMethod.GET,
                new HttpEntity<>(bearerHeaders()),
                String.class
        );

        JsonNode creedTags = objectMapper.readTree(response.getBody());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(creedTags).hasSize(9);
        assertThat(creedTags.get(0).get("code").asText()).isEqualTo("WARRIOR");
        assertThat(creedTags.get(0).get("name").asText()).isEqualTo("무인");
        assertThat(creedTags.get(8).get("code").asText()).isEqualTo("CUSTOM");
    }

    @Test
    void getCreedsReturnsSeededCreedMasterData() throws Exception {
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/character-masters/creeds",
                HttpMethod.GET,
                new HttpEntity<>(bearerHeaders()),
                String.class
        );

        JsonNode creeds = objectMapper.readTree(response.getBody());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(creeds).hasSize(19);
        assertThat(creeds.get(0).get("code").asText()).isEqualTo("PROTECTION");
        assertThat(creeds.get(0).get("tag").get("code").asText()).isEqualTo("WARRIOR");
        assertThat(creeds.get(17).get("name").asText()).isEqualTo("탐구");
        assertThat(creeds.get(18).get("code").asText()).isEqualTo("CUSTOM");
    }

    @Test
    void getClassGroupsReturnsArchetypeOrderedGroups() throws Exception {
        ResponseEntity<String> response = restTemplate.exchange(
                "/api/character-masters/class-groups",
                HttpMethod.GET,
                new HttpEntity<>(bearerHeaders()),
                String.class
        );

        JsonNode groups = objectMapper.readTree(response.getBody());

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(groups).hasSize(4);
        assertThat(groups.get(0).get("archetype").asText()).isEqualTo("WARRIOR");
        assertThat(groups.get(0).get("classes")).hasSize(3);
        assertThat(groups.get(1).get("archetype").asText()).isEqualTo("HEALER");
        assertThat(groups.get(2).get("archetype").asText()).isEqualTo("WEAPON_ATTACKER");
        assertThat(groups.get(3).get("archetype").asText()).isEqualTo("MAGIC_ATTACKER");
    }

    private HttpHeaders bearerHeaders() {
        ResponseEntity<AuthResponse> response = restTemplate.postForEntity(
                "/api/auth/register",
                new RegisterRequest(uniqueEmail(), "Master Viewer", "password123"),
                AuthResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(response.getBody().accessToken());
        return headers;
    }

    private String uniqueEmail() {
        return "character-master-" + UUID.randomUUID() + "@example.com";
    }
}
