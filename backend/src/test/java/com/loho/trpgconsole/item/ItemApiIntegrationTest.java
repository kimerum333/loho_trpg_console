package com.loho.trpgconsole.item;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.core.io.ByteArrayResource;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.TestConstructor;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.testcontainers.containers.PostgreSQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import com.loho.trpgconsole.auth.presentation.AuthResponse;
import com.loho.trpgconsole.auth.presentation.LoginRequest;
import com.loho.trpgconsole.auth.presentation.RegisterRequest;
import com.loho.trpgconsole.item.domain.ItemCategory;
import com.loho.trpgconsole.item.domain.ItemSourceRowKind;
import com.loho.trpgconsole.item.domain.ItemWeaponAttackType;
import com.loho.trpgconsole.item.domain.ItemWeaponType;
import com.loho.trpgconsole.item.domain.PrefixSubmissionStatus;
import com.loho.trpgconsole.item.presentation.ItemImportPreviewResponse;
import com.loho.trpgconsole.item.presentation.ItemImportResultResponse;
import com.loho.trpgconsole.item.presentation.ItemResponse;
import com.loho.trpgconsole.item.presentation.PrefixEffectFormRequest;
import com.loho.trpgconsole.item.presentation.PrefixEffectResponse;
import com.loho.trpgconsole.item.presentation.PrefixEffectSubmissionResponse;
import com.loho.trpgconsole.item.presentation.RejectPrefixEffectRequest;
import com.loho.trpgconsole.member.domain.Member;
import com.loho.trpgconsole.member.domain.MemberRepository;
import com.loho.trpgconsole.member.domain.MemberRole;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class ItemApiIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    private final TestRestTemplate restTemplate;
    private final MemberRepository memberRepository;

    ItemApiIntegrationTest(TestRestTemplate restTemplate, MemberRepository memberRepository) {
        this.restTemplate = restTemplate;
        this.memberRepository = memberRepository;
    }

    @Test
    void itemEndpointsRequireAuthentication() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/items", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void memberCanSubmitPrefixEffectAndAdminCanApproveWithEdits() {
        RegisteredMember player = registerMember("prefix-submit-player");
        RegisteredMember admin = registerAdmin("prefix-submit-admin");

        ResponseEntity<PrefixEffectSubmissionResponse> submitted = restTemplate.exchange(
                "/api/prefix-effect-submissions",
                HttpMethod.POST,
                new HttpEntity<>(
                        new PrefixEffectFormRequest(
                                "  응원의  ",
                                2,
                                false,
                                "  [머리]  ",
                                "  〈음유시인〉 전용  ",
                                List.of("응원봉", "응원봉", "상급 응원봉", " "),
                                true,
                                "  아군의 사기를 북돋운다.  "
                        ),
                        player.headers()
                ),
                PrefixEffectSubmissionResponse.class
        );

        assertThat(submitted.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(submitted.getBody()).isNotNull();
        assertThat(submitted.getBody().status()).isEqualTo(PrefixSubmissionStatus.SUBMITTED);
        assertThat(submitted.getBody().name()).isEqualTo("응원의");
        assertThat(submitted.getBody().applicableRaw()).isEqualTo("[머리]");
        assertThat(submitted.getBody().exclusiveRequirementRaw()).isEqualTo("〈음유시인〉 전용");
        assertThat(submitted.getBody().applicableItemNames()).containsExactly("응원봉", "상급 응원봉");
        assertThat(submitted.getBody().effect()).isEqualTo("아군의 사기를 북돋운다.");

        ResponseEntity<PrefixEffectSubmissionResponse[]> adminList = restTemplate.exchange(
                "/api/admin/prefix-effects/submissions",
                HttpMethod.GET,
                new HttpEntity<>(admin.headers()),
                PrefixEffectSubmissionResponse[].class
        );

        assertThat(adminList.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(adminList.getBody()).isNotNull();
        assertThat(adminList.getBody())
                .filteredOn(submission -> submission.id().equals(submitted.getBody().id()))
                .singleElement()
                .satisfies(submission -> assertThat(submission.submittedByDisplayName()).isEqualTo("prefix-submit-player"));

        ResponseEntity<PrefixEffectSubmissionResponse> approved = restTemplate.exchange(
                "/api/admin/prefix-effects/submissions/" + submitted.getBody().id() + "/approve",
                HttpMethod.POST,
                new HttpEntity<>(
                        new PrefixEffectFormRequest(
                                "응원의 깃털",
                                3,
                                true,
                                "[머리][외투]",
                                "〈음유시인〉 전용",
                                List.of("응원봉", "상급 응원봉"),
                                false,
                                "승인 과정에서 효과를 정리했다."
                        ),
                        admin.headers()
                ),
                PrefixEffectSubmissionResponse.class
        );

        assertThat(approved.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(approved.getBody()).isNotNull();
        assertThat(approved.getBody().status()).isEqualTo(PrefixSubmissionStatus.APPROVED);
        assertThat(approved.getBody().reviewedByDisplayName()).isEqualTo("prefix-submit-admin");
        assertThat(approved.getBody().resultingPrefixEffectId()).isNotNull();

        ResponseEntity<PrefixEffectSubmissionResponse[]> mine = restTemplate.exchange(
                "/api/prefix-effect-submissions/mine",
                HttpMethod.GET,
                new HttpEntity<>(player.headers()),
                PrefixEffectSubmissionResponse[].class
        );

        assertThat(mine.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(mine.getBody()).isNotNull();
        assertThat(mine.getBody())
                .filteredOn(submission -> submission.id().equals(submitted.getBody().id()))
                .singleElement()
                .satisfies(submission -> assertThat(submission.status()).isEqualTo(PrefixSubmissionStatus.APPROVED));

        ResponseEntity<PrefixEffectResponse[]> prefixes = restTemplate.exchange(
                "/api/items/prefix-effects",
                HttpMethod.GET,
                new HttpEntity<>(player.headers()),
                PrefixEffectResponse[].class
        );

        assertThat(prefixes.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(prefixes.getBody()).isNotNull();
        assertThat(prefixes.getBody())
                .filteredOn(prefix -> prefix.id().equals(approved.getBody().resultingPrefixEffectId()))
                .singleElement()
                .satisfies(prefix -> {
                    assertThat(prefix.name()).isEqualTo("응원의 깃털");
                    assertThat(prefix.magicGrade()).isEqualTo(3);
                    assertThat(prefix.repeatable()).isTrue();
                    assertThat(prefix.applicableRaw()).isEqualTo("[머리][외투]");
                    assertThat(prefix.applicableItemNames()).containsExactly("응원봉", "상급 응원봉");
                    assertThat(prefix.submittedByDisplayName()).isEqualTo("prefix-submit-player");
                    assertThat(prefix.approvedByDisplayName()).isEqualTo("prefix-submit-admin");
                });
    }

    @Test
    void onlyAdminCanReviewPrefixEffectSubmissionsAndCannotReviewTwice() {
        RegisteredMember player = registerMember("prefix-review-player");
        RegisteredMember admin = registerAdmin("prefix-review-admin");

        PrefixEffectSubmissionResponse submission = submitPrefixEffect(player, "검토대기");

        ResponseEntity<String> forbidden = restTemplate.exchange(
                "/api/admin/prefix-effects/submissions",
                HttpMethod.GET,
                new HttpEntity<>(player.headers()),
                String.class
        );

        assertThat(forbidden.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);

        ResponseEntity<PrefixEffectSubmissionResponse> rejected = restTemplate.exchange(
                "/api/admin/prefix-effects/submissions/" + submission.id() + "/reject",
                HttpMethod.POST,
                new HttpEntity<>(new RejectPrefixEffectRequest("원본 효과 확인이 필요합니다."), admin.headers()),
                PrefixEffectSubmissionResponse.class
        );

        assertThat(rejected.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(rejected.getBody()).isNotNull();
        assertThat(rejected.getBody().status()).isEqualTo(PrefixSubmissionStatus.REJECTED);
        assertThat(rejected.getBody().decisionNote()).isEqualTo("원본 효과 확인이 필요합니다.");

        ResponseEntity<String> rejectedAgain = restTemplate.exchange(
                "/api/admin/prefix-effects/submissions/" + submission.id() + "/reject",
                HttpMethod.POST,
                new HttpEntity<>(new RejectPrefixEffectRequest("두 번째 반려"), admin.headers()),
                String.class
        );

        assertThat(rejectedAgain.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void adminCanDryRunAndImportItemCsvs() {
        RegisteredMember admin = registerAdmin("item-import-admin");
        List<CsvFixture> fixtures = List.of(
                new CsvFixture("items.csv", itemCsvFixture()),
                new CsvFixture("events.csv", shiftedSummonFixture()),
                new CsvFixture("prefix.csv", prefixCsvFixture())
        );

        ResponseEntity<ItemImportPreviewResponse> preview = restTemplate.exchange(
                "/api/admin/item-imports/dry-run",
                HttpMethod.POST,
                multipart(fixtures, admin.headers()),
                ItemImportPreviewResponse.class
        );

        assertThat(preview.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(preview.getBody()).isNotNull();
        assertThat(preview.getBody().issueCount()).isZero();
        assertThat(preview.getBody().itemRows()).isEqualTo(3);
        assertThat(preview.getBody().prefixRows()).isEqualTo(11);
        assertThat(preview.getBody().relatedPowerRows()).isEqualTo(1);
        assertThat(preview.getBody().shiftedRows()).isEqualTo(1);

        ResponseEntity<ItemImportResultResponse> imported = restTemplate.exchange(
                "/api/admin/item-imports",
                HttpMethod.POST,
                multipart(fixtures, admin.headers()),
                ItemImportResultResponse.class
        );

        assertThat(imported.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(imported.getBody()).isNotNull();
        assertThat(imported.getBody().createdItems()).isEqualTo(3);
        assertThat(imported.getBody().createdPrefixEffects()).isEqualTo(11);

        ResponseEntity<ItemImportResultResponse> importedAgain = restTemplate.exchange(
                "/api/admin/item-imports",
                HttpMethod.POST,
                multipart(fixtures, admin.headers()),
                ItemImportResultResponse.class
        );

        assertThat(importedAgain.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(importedAgain.getBody().createdItems()).isZero();
        assertThat(importedAgain.getBody().updatedItems()).isEqualTo(3);
        assertThat(importedAgain.getBody().updatedPrefixEffects()).isEqualTo(11);

        ResponseEntity<ItemResponse[]> listed = restTemplate.exchange(
                "/api/items",
                HttpMethod.GET,
                new HttpEntity<>(admin.headers()),
                ItemResponse[].class
        );

        assertThat(listed.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listed.getBody()).isNotNull();
        assertThat(listed.getBody())
                .filteredOn(item -> item.name().equals("샘플 롱보우"))
                .singleElement()
                .satisfies(item -> {
                    assertThat(item.category()).isEqualTo(ItemCategory.WEAPON);
                    assertThat(item.weaponType()).isEqualTo(ItemWeaponType.BOW);
                    assertThat(item.weaponAttackType()).isEqualTo(ItemWeaponAttackType.RANGED);
                    assertThat(item.attackPower()).isEqualTo(5);
                });
        assertThat(listed.getBody())
                .filteredOn(item -> item.name().equals("쁘띠나리히메 인형"))
                .singleElement()
                .satisfies(item -> {
                    assertThat(item.category()).isEqualTo(ItemCategory.SUMMON);
                    assertThat(item.rank()).isEqualTo(6);
                    assertThat(item.magicGrade()).isEqualTo(2);
                    assertThat(item.price()).isEqualTo(150);
                    assertThat(item.sourceRowKind()).isEqualTo(ItemSourceRowKind.SHIFTED_SUMMON);
                    assertThat(item.relatedPowers()).hasSize(1);
                    assertThat(item.relatedPowers().get(0).name()).isEqualTo("쁘띠나리히메의 시중들기");
                });

        ResponseEntity<PrefixEffectResponse[]> prefixes = restTemplate.exchange(
                "/api/items/prefix-effects",
                HttpMethod.GET,
                new HttpEntity<>(admin.headers()),
                PrefixEffectResponse[].class
        );

        assertThat(prefixes.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(prefixes.getBody()).hasSize(11);
        assertThat(prefixes.getBody())
                .filteredOn(prefix -> prefix.name().equals("강력의"))
                .singleElement()
                .satisfies(prefix -> {
                    assertThat(prefix.name()).isEqualTo("강력의");
                    assertThat(prefix.magicGrade()).isEqualTo(1);
                    assertThat(prefix.applicableRaw()).isEqualTo("[양손] 무기");
                });
        assertThat(prefixes.getBody())
                .filteredOn(prefix -> prefix.name().equals("냉기의"))
                .singleElement()
                .satisfies(prefix -> {
                    assertThat(prefix.magicGrade()).isEqualTo(1);
                    assertThat(prefix.repeatable()).isTrue();
                    assertThat(prefix.effect()).contains("선택값: [냉기]");
                });
        assertThat(prefixes.getBody())
                .filteredOn(prefix -> prefix.name().equals("역경의"))
                .singleElement()
                .satisfies(prefix -> assertThat(prefix.uniquePossessionLimit()).isTrue());
        assertThat(prefixes.getBody())
                .filteredOn(prefix -> prefix.name().equals("극기의"))
                .singleElement()
                .satisfies(prefix -> assertThat(prefix.exclusiveRequirementRaw()).isEqualTo("〈전사직〉 전용"));
        assertThat(prefixes.getBody())
                .filteredOn(prefix -> prefix.name().equals("발도술의"))
                .singleElement()
                .satisfies(prefix -> assertThat(prefix.applicableItemNames()).containsExactly("무기집", "상급 무기집"));
        assertThat(prefixes.getBody())
                .noneMatch(prefix -> prefix.name().equals("개조의"));
        assertThat(prefixes.getBody())
                .filteredOn(prefix -> prefix.name().equals("개조의(검)"))
                .singleElement()
                .satisfies(prefix -> assertThat(prefix.effect()).contains("선택값: [검]"));
        assertThat(prefixes.getBody())
                .filteredOn(prefix -> prefix.name().equals("개조의(창)"))
                .singleElement()
                .satisfies(prefix -> assertThat(prefix.effect()).contains("선택값: [창]"));
    }

    private PrefixEffectSubmissionResponse submitPrefixEffect(RegisteredMember member, String name) {
        ResponseEntity<PrefixEffectSubmissionResponse> response = restTemplate.exchange(
                "/api/prefix-effect-submissions",
                HttpMethod.POST,
                new HttpEntity<>(
                        new PrefixEffectFormRequest(
                                name,
                                1,
                                false,
                                "[한손] 무기",
                                null,
                                List.of(),
                                false,
                                "테스트 효과"
                        ),
                        member.headers()
                ),
                PrefixEffectSubmissionResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(response.getBody()).isNotNull();
        return response.getBody();
    }

    private RegisteredMember registerMember(String emailPrefix) {
        ResponseEntity<AuthResponse> registered = restTemplate.postForEntity(
                "/api/auth/register",
                new RegisterRequest(uniqueEmail(emailPrefix), emailPrefix, "password123"),
                AuthResponse.class
        );

        assertThat(registered.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(registered.getBody()).isNotNull();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(registered.getBody().accessToken());
        return new RegisteredMember(registered.getBody(), headers);
    }

    private RegisteredMember registerAdmin(String emailPrefix) {
        RegisteredMember registered = registerMember(emailPrefix);

        Member member = memberRepository.findById(registered.auth().member().id()).orElseThrow();
        member.changeRole(MemberRole.ADMIN);
        memberRepository.saveAndFlush(member);

        ResponseEntity<AuthResponse> response = restTemplate.postForEntity(
                "/api/auth/login",
                new LoginRequest(member.getEmail(), "password123"),
                AuthResponse.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).isNotNull();

        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(response.getBody().accessToken());
        return new RegisteredMember(response.getBody(), headers);
    }

    private HttpEntity<MultiValueMap<String, Object>> multipart(List<CsvFixture> fixtures, HttpHeaders authHeaders) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(authHeaders.getFirst(HttpHeaders.AUTHORIZATION).replace("Bearer ", ""));
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        for (CsvFixture fixture : fixtures) {
            body.add("files", new ByteArrayResource(fixture.content().getBytes(StandardCharsets.UTF_8)) {
                @Override
                public String getFilename() {
                    return fixture.filename();
                }
            });
        }
        return new HttpEntity<>(body, headers);
    }

    private String itemCsvFixture() {
        return """
                이름,분류,랭크,태그,공격력,명중치,사거리,물리방어,마법방어,마력,행동력,가격,효과,MG 1
                ,일반 아이템: 무기 / 양손,,,,,,,,,,,,,
                샘플 롱보우,무기,2,[양손] [활],5,,4Sq,,,,,80,테스트 활,
                샘플 실드,방패,1,[한손] [방패],,,,3,2,,,50,방패 효과,
                """;
    }

    private String shiftedSummonFixture() {
        return """
                이름,분류,랭크,태그,공격력,명중치,사거리,물리방어,마법방어,마력,행동력,타이밍,대상,판정,가격,효과,추가된 이벤트
                쁘띠나리히메 인형,6,2,[소환] [준비] [비매품],인스턴트,자신,지근,없음,-,150,소환 효과,,,,,,미궁
                쁘띠나리히메의 시중들기,,,[EX파워],행동,본문,본문,없음,본문,,EX 효과,,,,,,
                """;
    }

    private String prefixCsvFixture() {
        return """
                ,,,,
                ,MG,접두어,대응 태그,아이템 효과
                ,1,강력의,[양손] 무기,이 무기의 공격력에 +3.
                ,1,화염의,"모든 무기, [악기]","아이템에 [화염] 태그를 추가한다(이 효과를 선택할 때 태그를 [냉기], [전격] 중 하나로 바꾸어도 좋다. 그 경우 접두어를 [냉기의], [전격의]로 변경할 것). 이 프리픽스드는 다른 프리픽스드를 부여할 때 단 한 번 추가로 부여할 수 있으며, 이 프리픽스드를 중복해 선택할 수는 없다."
                ,2,역경의,[보조장비],이 프리픽스드가 적용된 아이템은 2개 이상 소지할 수 없다.
                ,3,극기의,〈전사직〉 전용인 [머리],효과.
                ,3,발도술의,"무기집, 상급 무기집",효과.
                ,2,개조의,[백병공격] 가능한 무기,"〈휴먼〉 전용. 당신이 이 아이템을 [손 슬롯]에 장비했을 때에 한해 이 아이템에 [검] 태그를 추가한다(이 효과를 선택할 때 태그를 [창], [둔기/도끼], [카타나] 중 하나로 바꾸어도 좋다). 이 프리픽스드는 다른 프리픽스드를 부여할 때 단 한 번 추가로 부여할 수 있으며, 이 프리픽스드를 중복해 선택할 수는 없다."
                """;
    }

    private String uniqueEmail(String prefix) {
        return prefix + "-" + UUID.randomUUID() + "@example.com";
    }

    private record RegisteredMember(AuthResponse auth, HttpHeaders headers) {
    }

    private record CsvFixture(String filename, String content) {
    }
}
