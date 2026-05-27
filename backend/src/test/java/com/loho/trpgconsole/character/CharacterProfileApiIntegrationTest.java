package com.loho.trpgconsole.character;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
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
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.context.TestConstructor;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.loho.trpgconsole.auth.presentation.AuthResponse;
import com.loho.trpgconsole.auth.presentation.RegisterRequest;
import com.loho.trpgconsole.character.application.CharacterProfileService;
import com.loho.trpgconsole.character.domain.CharacterGender;
import com.loho.trpgconsole.character.domain.CharacterSlotType;
import com.loho.trpgconsole.character.domain.CharacterStatus;
import com.loho.trpgconsole.character.presentation.CharacterProfileResponse;
import com.loho.trpgconsole.character.presentation.RejectCharacterProfileRequest;
import com.loho.trpgconsole.character.presentation.SaveCharacterProfileRequest;
import com.loho.trpgconsole.image.application.ImageAssetService;
import com.loho.trpgconsole.image.domain.ImageAsset;
import com.loho.trpgconsole.image.domain.ImageAssetRepository;
import com.loho.trpgconsole.image.domain.ImageAssetStatus;
import com.loho.trpgconsole.member.domain.Member;
import com.loho.trpgconsole.member.domain.MemberRepository;
import com.loho.trpgconsole.member.domain.MemberRole;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class CharacterProfileApiIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    private final TestRestTemplate restTemplate;
    private final ObjectMapper objectMapper;
    private final MemberRepository memberRepository;
    private final CharacterProfileService characterProfileService;
    private final ImageAssetService imageAssetService;
    private final ImageAssetRepository imageAssetRepository;

    CharacterProfileApiIntegrationTest(
            TestRestTemplate restTemplate,
            ObjectMapper objectMapper,
            MemberRepository memberRepository,
            CharacterProfileService characterProfileService,
            ImageAssetService imageAssetService,
            ImageAssetRepository imageAssetRepository
    ) {
        this.restTemplate = restTemplate;
        this.restTemplate.getRestTemplate().setRequestFactory(new HttpComponentsClientHttpRequestFactory());
        this.objectMapper = objectMapper;
        this.memberRepository = memberRepository;
        this.characterProfileService = characterProfileService;
        this.imageAssetService = imageAssetService;
        this.imageAssetRepository = imageAssetRepository;
    }

    @DynamicPropertySource
    static void imageStorageProperties(DynamicPropertyRegistry registry) {
        registry.add("loho.storage.image-directory", () -> "build/test-images");
    }

    @Test
    void createCharacterProfileCreatesDraftWithSelectedMasterData() {
        RegisteredMember player = registerPlayer("profile-create");

        ResponseEntity<CharacterProfileResponse> response = createCharacter(player.headers(), "아카츠키");

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        assertThat(response.getBody().nickname()).isEqualTo("아카츠키");
        assertThat(response.getBody().ownerId()).isEqualTo(player.auth().member().id());
        assertThat(response.getBody().status()).isEqualTo(CharacterStatus.PROFILE_DRAFT);
        assertThat(response.getBody().slotType()).isEqualTo(CharacterSlotType.BASE);
        assertThat(response.getBody().race().code()).isEqualTo("HUMAN");
        assertThat(response.getBody().characterClass().code()).isEqualTo("GUARDIAN");
        assertThat(response.getBody().characterClass().archetype().name()).isEqualTo("WARRIOR");
        assertThat(response.getBody().customTags()).containsExactly("초보자", "전위");
    }

    @Test
    void portraitImageIsConnectedWhenProfileIsSavedAndPreviousImageBecomesOrphanOnReplace() {
        RegisteredMember player = registerPlayer("profile-portrait");
        ImageAsset firstPortrait = uploadTestImage(player.auth().member().id(), "first.png");

        ResponseEntity<CharacterProfileResponse> created = restTemplate.exchange(
                "/api/characters",
                HttpMethod.POST,
                new HttpEntity<>(profileRequest("초상화", firstPortrait.getId()), player.headers()),
                CharacterProfileResponse.class
        );

        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getBody().portraitImageId()).isEqualTo(firstPortrait.getId());
        assertThat(created.getBody().thumbnailPortraitUrl()).isEqualTo("/api/images/" + firstPortrait.getId() + "/content");
        assertThat(imageAssetRepository.findById(firstPortrait.getId()).orElseThrow().getStatus())
                .isEqualTo(ImageAssetStatus.CONNECTED);

        ImageAsset nextPortrait = uploadTestImage(player.auth().member().id(), "next.png");
        ResponseEntity<CharacterProfileResponse> updated = restTemplate.exchange(
                "/api/characters/{id}",
                HttpMethod.PUT,
                new HttpEntity<>(profileRequest("초상화", nextPortrait.getId()), player.headers()),
                CharacterProfileResponse.class,
                created.getBody().id()
        );

        assertThat(updated.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updated.getBody().portraitImageId()).isEqualTo(nextPortrait.getId());
        assertThat(imageAssetRepository.findById(firstPortrait.getId()).orElseThrow().getStatus())
                .isEqualTo(ImageAssetStatus.ORPHAN);
        assertThat(imageAssetRepository.findById(nextPortrait.getId()).orElseThrow().getStatus())
                .isEqualTo(ImageAssetStatus.CONNECTED);
    }

    @Test
    void submitAndApproveProfileMovesCharacterToSheetDraft() throws Exception {
        RegisteredMember player = registerPlayer("profile-approve-player");
        RegisteredMember gm = registerGm("profile-approve-gm");
        CharacterProfileResponse created = createCharacter(player.headers(), "시로에").getBody();

        ResponseEntity<CharacterProfileResponse> submitted = postCharacterAction(
                player.headers(),
                created.id(),
                "submit"
        );

        assertThat(submitted.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(submitted.getBody().status()).isEqualTo(CharacterStatus.PROFILE_SUBMITTED);
        assertThat(submitted.getBody().submittedAt()).isNotNull();

        ResponseEntity<String> pending = restTemplate.exchange(
                "/api/characters/pending-review",
                HttpMethod.GET,
                new HttpEntity<>(gm.headers()),
                String.class
        );
        JsonNode pendingProfiles = objectMapper.readTree(pending.getBody());

        assertThat(pending.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(pendingProfiles).hasSize(1);
        assertThat(pendingProfiles.get(0).get("id").asText()).isEqualTo(created.id().toString());

        ResponseEntity<CharacterProfileResponse> approved = postCharacterAction(
                gm.headers(),
                created.id(),
                "approve"
        );

        assertThat(approved.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(approved.getBody().status()).isEqualTo(CharacterStatus.SHEET_DRAFT);
        assertThat(approved.getBody().approvedByMemberId()).isEqualTo(gm.auth().member().id());
        assertThat(approved.getBody().approvedAt()).isNotNull();
    }

    @Test
    void rejectedProfileCanBeEditedAndSubmittedAgain() {
        RegisteredMember player = registerPlayer("profile-reject-player");
        RegisteredMember gm = registerGm("profile-reject-gm");
        CharacterProfileResponse created = createCharacter(player.headers(), "냥타").getBody();
        postCharacterAction(player.headers(), created.id(), "submit");

        ResponseEntity<CharacterProfileResponse> rejected = restTemplate.exchange(
                "/api/characters/{id}/reject",
                HttpMethod.POST,
                new HttpEntity<>(new RejectCharacterProfileRequest("설정 보강 필요"), gm.headers()),
                CharacterProfileResponse.class,
                created.id()
        );

        assertThat(rejected.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(rejected.getBody().status()).isEqualTo(CharacterStatus.PROFILE_REJECTED);
        assertThat(rejected.getBody().rejectionReason()).isEqualTo("설정 보강 필요");

        ResponseEntity<CharacterProfileResponse> updated = restTemplate.exchange(
                "/api/characters/{id}",
                HttpMethod.PUT,
                new HttpEntity<>(profileRequest("냥타", "백스토리를 더 보강했다."), player.headers()),
                CharacterProfileResponse.class,
                created.id()
        );

        assertThat(updated.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updated.getBody().status()).isEqualTo(CharacterStatus.PROFILE_REJECTED);
        assertThat(updated.getBody().rejectionReason()).isNull();
        assertThat(updated.getBody().backstory()).isEqualTo("백스토리를 더 보강했다.");

        ResponseEntity<CharacterProfileResponse> resubmitted = postCharacterAction(
                player.headers(),
                created.id(),
                "submit"
        );

        assertThat(resubmitted.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(resubmitted.getBody().status()).isEqualTo(CharacterStatus.PROFILE_SUBMITTED);
    }

    @Test
    void nicknameIsGloballyUniqueIgnoringCase() {
        RegisteredMember first = registerPlayer("profile-nickname-first");
        RegisteredMember second = registerPlayer("profile-nickname-second");

        ResponseEntity<CharacterProfileResponse> created = createCharacter(first.headers(), "UniqueName");
        ResponseEntity<String> duplicated = restTemplate.exchange(
                "/api/characters",
                HttpMethod.POST,
                new HttpEntity<>(profileRequest("uniquename"), second.headers()),
                String.class
        );

        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(duplicated.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    void deletePendingBaseCharacterCanBeRestoredAndKeepsBaseSlotUntilArchived() {
        RegisteredMember player = registerPlayer("profile-slot");
        CharacterProfileResponse first = createCharacter(player.headers(), "슬롯1").getBody();
        createCharacter(player.headers(), "슬롯2");
        createCharacter(player.headers(), "슬롯3");
        createCharacter(player.headers(), "슬롯4");

        ResponseEntity<String> overLimit = restTemplate.exchange(
                "/api/characters",
                HttpMethod.POST,
                new HttpEntity<>(profileRequest("슬롯5"), player.headers()),
                String.class
        );
        assertThat(overLimit.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);

        ResponseEntity<CharacterProfileResponse> deletePending = postCharacterAction(
                player.headers(),
                first.id(),
                "delete-request"
        );
        ResponseEntity<String> stillOverLimit = restTemplate.exchange(
                "/api/characters",
                HttpMethod.POST,
                new HttpEntity<>(profileRequest("슬롯5"), player.headers()),
                String.class
        );
        ResponseEntity<CharacterProfileResponse> restored = postCharacterAction(
                player.headers(),
                first.id(),
                "restore-deletion"
        );

        assertThat(deletePending.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(deletePending.getBody().status()).isEqualTo(CharacterStatus.DELETE_PENDING);
        assertThat(deletePending.getBody().deletionRequestedAt()).isNotNull();
        assertThat(stillOverLimit.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
        assertThat(restored.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(restored.getBody().status()).isEqualTo(CharacterStatus.PROFILE_DRAFT);
        assertThat(restored.getBody().deletionRequestedAt()).isNull();
    }

    @Test
    void expiredDeletePendingCharacterIsArchivedAndPortraitBecomesOrphan() {
        RegisteredMember player = registerPlayer("profile-expired-delete");
        ImageAsset portrait = uploadTestImage(player.auth().member().id(), "delete.png");
        CharacterProfileResponse created = restTemplate.exchange(
                "/api/characters",
                HttpMethod.POST,
                new HttpEntity<>(profileRequest("삭제대기", portrait.getId()), player.headers()),
                CharacterProfileResponse.class
        ).getBody();

        postCharacterAction(player.headers(), created.id(), "delete-request");
        int archivedCount = characterProfileService.archiveExpiredDeletionPendingProfiles(
                Instant.now().plus(Duration.ofDays(2))
        );
        CharacterProfileResponse archived = restTemplate.exchange(
                "/api/characters/{id}",
                HttpMethod.GET,
                new HttpEntity<>(player.headers()),
                CharacterProfileResponse.class,
                created.id()
        ).getBody();
        ResponseEntity<CharacterProfileResponse> recreated = createCharacter(player.headers(), "삭제후생성");

        assertThat(archivedCount).isEqualTo(1);
        assertThat(archived.status()).isEqualTo(CharacterStatus.ARCHIVED);
        assertThat(archived.portraitImageId()).isNull();
        assertThat(imageAssetRepository.findById(portrait.getId()).orElseThrow().getStatus())
                .isEqualTo(ImageAssetStatus.ORPHAN);
        assertThat(recreated.getStatusCode()).isEqualTo(HttpStatus.CREATED);
    }

    @Test
    void playerCannotUseReviewEndpoints() {
        RegisteredMember player = registerPlayer("profile-review-forbidden");

        ResponseEntity<String> response = restTemplate.exchange(
                "/api/characters/pending-review",
                HttpMethod.GET,
                new HttpEntity<>(player.headers()),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    private ResponseEntity<CharacterProfileResponse> createCharacter(HttpHeaders headers, String nickname) {
        return restTemplate.exchange(
                "/api/characters",
                HttpMethod.POST,
                new HttpEntity<>(profileRequest(nickname), headers),
                CharacterProfileResponse.class
        );
    }

    private ResponseEntity<CharacterProfileResponse> postCharacterAction(
            HttpHeaders headers,
            UUID characterId,
            String action
    ) {
        return restTemplate.exchange(
                "/api/characters/{id}/" + action,
                HttpMethod.POST,
                new HttpEntity<>(headers),
                CharacterProfileResponse.class,
                characterId
        );
    }

    private SaveCharacterProfileRequest profileRequest(String nickname) {
        return profileRequest(nickname, "아키바에서 활동하던 모험자의 배경 이야기.");
    }

    private SaveCharacterProfileRequest profileRequest(String nickname, String backstory) {
        return new SaveCharacterProfileRequest(
                nickname,
                nickname + " 현실명",
                90,
                0,
                1,
                CharacterGender.FEMALE,
                "20대",
                "HUMAN",
                "GUARDIAN",
                "HOUSEKEEPER",
                "PROTECTION",
                null,
                null,
                null,
                null,
                null,
                "https://example.com/portraits/" + nickname + ".png",
                "https://example.com/portraits/" + nickname + "-thumb.png",
                List.of("초보자", "전위"),
                backstory
        );
    }

    private SaveCharacterProfileRequest profileRequest(String nickname, UUID portraitImageId) {
        return new SaveCharacterProfileRequest(
                nickname,
                nickname + " 현실명",
                90,
                0,
                1,
                CharacterGender.FEMALE,
                "20대",
                "HUMAN",
                "GUARDIAN",
                "HOUSEKEEPER",
                "PROTECTION",
                null,
                null,
                null,
                null,
                portraitImageId,
                null,
                null,
                List.of("초보자", "전위"),
                "아키바에서 활동하던 모험자의 배경 이야기."
        );
    }

    private ImageAsset uploadTestImage(UUID uploaderId, String filename) {
        byte[] png = new byte[] {
                (byte) 0x89, 0x50, 0x4E, 0x47,
                0x0D, 0x0A, 0x1A, 0x0A,
                0x00, 0x00, 0x00, 0x00
        };
        return imageAssetService.upload(
                uploaderId,
                new MockMultipartFile("file", filename, "image/png", png)
        );
    }

    private RegisteredMember registerPlayer(String emailPrefix) {
        ResponseEntity<AuthResponse> response = restTemplate.postForEntity(
                "/api/auth/register",
                new RegisterRequest(uniqueEmail(emailPrefix), emailPrefix, "password123"),
                AuthResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(response.getBody().accessToken());
        return new RegisteredMember(response.getBody(), headers);
    }

    private RegisteredMember registerGm(String emailPrefix) {
        RegisteredMember registered = registerPlayer(emailPrefix);
        Member member = memberRepository.findById(registered.auth().member().id()).orElseThrow();
        member.changeRole(MemberRole.GM);
        memberRepository.saveAndFlush(member);
        return registered;
    }

    private String uniqueEmail(String prefix) {
        return prefix + "-" + UUID.randomUUID() + "@example.com";
    }

    private record RegisteredMember(AuthResponse auth, HttpHeaders headers) {
    }
}
