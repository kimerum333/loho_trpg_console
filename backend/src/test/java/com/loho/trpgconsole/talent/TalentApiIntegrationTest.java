package com.loho.trpgconsole.talent;

import static org.assertj.core.api.Assertions.assertThat;

import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;

import org.springframework.core.io.ByteArrayResource;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.testcontainers.service.connection.ServiceConnection;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.HttpStatus;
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
import com.loho.trpgconsole.member.domain.Member;
import com.loho.trpgconsole.member.domain.MemberRepository;
import com.loho.trpgconsole.member.domain.MemberRole;
import com.loho.trpgconsole.talent.domain.TalentAcquisitionRestrictionType;
import com.loho.trpgconsole.talent.domain.TalentAttackType;
import com.loho.trpgconsole.talent.domain.TalentCheckStat;
import com.loho.trpgconsole.talent.domain.TalentCheckType;
import com.loho.trpgconsole.talent.domain.TalentEntryType;
import com.loho.trpgconsole.talent.domain.TalentKind;
import com.loho.trpgconsole.talent.domain.TalentPropAttribute;
import com.loho.trpgconsole.talent.domain.TalentPropType;
import com.loho.trpgconsole.talent.domain.TalentRangeType;
import com.loho.trpgconsole.talent.domain.TalentTargetSelection;
import com.loho.trpgconsole.talent.domain.TalentTargetType;
import com.loho.trpgconsole.talent.domain.TalentTiming;
import com.loho.trpgconsole.talent.domain.TalentUsageLimitFormula;
import com.loho.trpgconsole.talent.domain.TalentUsageLimitType;
import com.loho.trpgconsole.talent.presentation.TalentAcquisitionRestrictionRequest;
import com.loho.trpgconsole.talent.presentation.TalentImportPreviewResponse;
import com.loho.trpgconsole.talent.presentation.TalentImportResultResponse;
import com.loho.trpgconsole.talent.presentation.TalentPropRequest;
import com.loho.trpgconsole.talent.presentation.TalentRequest;
import com.loho.trpgconsole.talent.presentation.TalentResponse;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@TestConstructor(autowireMode = TestConstructor.AutowireMode.ALL)
class TalentApiIntegrationTest {

    @Container
    @ServiceConnection
    static final PostgreSQLContainer<?> postgres = new PostgreSQLContainer<>("postgres:16-alpine");

    private final TestRestTemplate restTemplate;
    private final MemberRepository memberRepository;

    TalentApiIntegrationTest(TestRestTemplate restTemplate, MemberRepository memberRepository) {
        this.restTemplate = restTemplate;
        this.memberRepository = memberRepository;
    }

    @Test
    void talentEndpointsRequireAuthentication() {
        ResponseEntity<String> response = restTemplate.getForEntity("/api/talents", String.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNAUTHORIZED);
    }

    @Test
    void playerCannotCreateTalent() {
        RegisteredMember player = registerPlayer("talent-player");

        ResponseEntity<String> response = restTemplate.exchange(
                "/api/talents",
                HttpMethod.POST,
                new HttpEntity<>(contestTalentRequest("FIERCE_STRIKE", "맹렬한 일격"), player.headers()),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.FORBIDDEN);
    }

    @Test
    void staffCanCreateAndUpdateTalentMasterData() {
        RegisteredMember gm = registerGm("talent-gm");

        ResponseEntity<TalentResponse> created = restTemplate.exchange(
                "/api/talents",
                HttpMethod.POST,
                new HttpEntity<>(contestTalentRequest("FIERCE_STRIKE", "맹렬한 일격"), gm.headers()),
                TalentResponse.class
        );

        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getBody()).isNotNull();
        assertThat(created.getBody().code()).isEqualTo("FIERCE_STRIKE");
        assertThat(created.getBody().checkType()).isEqualTo(TalentCheckType.CONTEST);
        assertThat(created.getBody().myContestStat()).isEqualTo(TalentCheckStat.HIT);
        assertThat(created.getBody().rangeSquares()).isEqualTo(3);
        assertThat(created.getBody().targetNumber()).isNull();
        assertThat(created.getBody().targetSelection()).isEqualTo(TalentTargetSelection.SELECTIVE);
        assertThat(created.getBody().attackType()).isEqualTo(TalentAttackType.SPECIAL_ATTACK);
        assertThat(created.getBody().usageLimitFormula()).isEqualTo(TalentUsageLimitFormula.SR_PLUS_FIXED);
        assertThat(created.getBody().usageLimitNumber()).isEqualTo(1);

        ResponseEntity<TalentResponse[]> listed = restTemplate.exchange(
                "/api/talents",
                HttpMethod.GET,
                new HttpEntity<>(gm.headers()),
                TalentResponse[].class
        );

        assertThat(listed.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(listed.getBody()).extracting(TalentResponse::code).contains("FIERCE_STRIKE");

        ResponseEntity<TalentResponse> updated = restTemplate.exchange(
                "/api/talents/{id}",
                HttpMethod.PUT,
                new HttpEntity<>(passiveTalentRequest("FIERCE_STRIKE", "맹렬한 일격"), gm.headers()),
                TalentResponse.class,
                created.getBody().id()
        );

        assertThat(updated.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(updated.getBody().checkType()).isEqualTo(TalentCheckType.NONE);
        assertThat(updated.getBody().myContestStat()).isNull();
        assertThat(updated.getBody().rangeSquares()).isNull();
        assertThat(updated.getBody().targetNumber()).isNull();
        assertThat(updated.getBody().usageLimitFormula()).isNull();
        assertThat(updated.getBody().usageLimitNumber()).isNull();
    }

    @Test
    void talentCanShowInstalledPropsAndGrantedExPowers() {
        RegisteredMember gm = registerGm("talent-relation-gm");
        TalentResponse exPower = restTemplate.exchange(
                "/api/talents",
                HttpMethod.POST,
                new HttpEntity<>(exPowerRequest("HORSE_KICK", "홀스 킥"), gm.headers()),
                TalentResponse.class
        ).getBody();

        ResponseEntity<TalentResponse> created = restTemplate.exchange(
                "/api/talents",
                HttpMethod.POST,
                new HttpEntity<>(propTalentRequest("POISON_GAS", "독가스 설치", exPower.id()), gm.headers()),
                TalentResponse.class
        );

        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getBody().props()).hasSize(1);
        assertThat(created.getBody().props().get(0).name()).isEqualTo("독가스");
        assertThat(created.getBody().props().get(0).pr()).isEqualTo(2);
        assertThat(created.getBody().props().get(0).propType()).isEqualTo(TalentPropType.TERRAIN);
        assertThat(created.getBody().grantedExPowers()).hasSize(1);
        assertThat(created.getBody().grantedExPowers().get(0).code()).isEqualTo("HORSE_KICK");
        assertThat(created.getBody().grantedExPowers().get(0).maxSr()).isEqualTo(1);
    }

    @Test
    void staffCanCreateCsvFriendlyTalentMetadata() {
        RegisteredMember gm = registerGm("talent-csv-gm");
        TalentRequest request = new TalentRequest(
                "OBSERVATION",
                "옵저베이션",
                TalentEntryType.STANDARD,
                1,
                TalentTiming.BRIEFING,
                "브리핑",
                TalentCheckType.BASIC,
                "기본(지각/식별난이도+2)",
                TalentCheckStat.PERCEPTION,
                null,
                TalentCheckStat.IDENTIFICATION_DIFFICULTY,
                "+2",
                TalentRangeType.TEXT,
                "본문",
                null,
                null,
                TalentTargetType.TEXT,
                "본문",
                null,
                null,
                null,
                0,
                0,
                "-",
                false,
                TalentKind.GENERAL,
                TalentAttackType.NOT_ATTACK,
                TalentUsageLimitType.UNLIMITED,
                null,
                null,
                "-",
                "다음 장면을 대상으로 기능한다.",
                4,
                true,
                List.of("일반", "정찰"),
                List.of(new TalentAcquisitionRestrictionRequest(
                        TalentAcquisitionRestrictionType.ARCHETYPE,
                        "WARRIOR",
                        "전사직",
                        "전사직",
                        1
                )),
                List.of(new TalentPropRequest(
                        null,
                        "독 안개",
                        null,
                        "1+(데들리 포이즌 SR×2)",
                        TalentPropType.SPACE,
                        TalentPropAttribute.MACHINE,
                        true,
                        true,
                        null,
                        null,
                        "체류한 대상에게 직접 데미지를 입히는 공간 프롭.",
                        "프롭 【독 안개】를 설치한다.",
                        1
                )),
                List.of()
        );

        ResponseEntity<TalentResponse> created = restTemplate.exchange(
                "/api/talents",
                HttpMethod.POST,
                new HttpEntity<>(request, gm.headers()),
                TalentResponse.class
        );

        assertThat(created.getStatusCode()).isEqualTo(HttpStatus.CREATED);
        assertThat(created.getBody().checkType()).isEqualTo(TalentCheckType.BASIC);
        assertThat(created.getBody().checkRaw()).isEqualTo("기본(지각/식별난이도+2)");
        assertThat(created.getBody().opponentCheckModifier()).isEqualTo("+2");
        assertThat(created.getBody().rangeType()).isEqualTo(TalentRangeType.TEXT);
        assertThat(created.getBody().targetType()).isEqualTo(TalentTargetType.TEXT);
        assertThat(created.getBody().costRaw()).isEqualTo("-");
        assertThat(created.getBody().usageLimitRaw()).isEqualTo("-");
        assertThat(created.getBody().tags()).containsExactly("일반", "정찰");
        assertThat(created.getBody().acquisitionRestrictions()).hasSize(1);
        assertThat(created.getBody().acquisitionRestrictions().get(0).restrictionType())
                .isEqualTo(TalentAcquisitionRestrictionType.ARCHETYPE);
        assertThat(created.getBody().props()).hasSize(1);
        assertThat(created.getBody().props().get(0).pr()).isNull();
        assertThat(created.getBody().props().get(0).prFormula()).isEqualTo("1+(데들리 포이즌 SR×2)");
    }

    @Test
    void adminCanDryRunAndImportTalentCsv() {
        RegisteredMember admin = registerAdmin("talent-import-admin");

        ResponseEntity<TalentImportPreviewResponse> preview = restTemplate.exchange(
                "/api/admin/talent-imports/dry-run",
                HttpMethod.POST,
                multipart(csvFixture(), admin.headers()),
                TalentImportPreviewResponse.class
        );

        assertThat(preview.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(preview.getBody()).isNotNull();
        assertThat(preview.getBody().issueCount()).isZero();
        assertThat(preview.getBody().talentRows()).isEqualTo(1);

        ResponseEntity<TalentImportResultResponse> imported = restTemplate.exchange(
                "/api/admin/talent-imports",
                HttpMethod.POST,
                multipart(csvFixture(), admin.headers()),
                TalentImportResultResponse.class
        );

        assertThat(imported.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(imported.getBody()).isNotNull();
        assertThat(imported.getBody().createdTalents()).isEqualTo(1);
        assertThat(imported.getBody().updatedTalents()).isZero();

        ResponseEntity<TalentImportResultResponse> importedAgain = restTemplate.exchange(
                "/api/admin/talent-imports",
                HttpMethod.POST,
                multipart(csvFixture(), admin.headers()),
                TalentImportResultResponse.class
        );

        assertThat(importedAgain.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(importedAgain.getBody().createdTalents()).isZero();
        assertThat(importedAgain.getBody().updatedTalents()).isEqualTo(1);

        ResponseEntity<TalentResponse[]> listed = restTemplate.exchange(
                "/api/talents",
                HttpMethod.GET,
                new HttpEntity<>(admin.headers()),
                TalentResponse[].class
        );

        assertThat(listed.getBody())
                .filteredOn(response -> response.name().equals("샘플 특수공격"))
                .singleElement()
                .extracting(TalentResponse::attackType)
                .isEqualTo(TalentAttackType.SPECIAL_ATTACK);
    }

    @Test
    void contestTalentRequiresContestStats() {
        RegisteredMember gm = registerGm("talent-invalid");
        TalentRequest request = new TalentRequest(
                "BROKEN_CONTEST",
                "깨진 대결 특기",
                TalentEntryType.STANDARD,
                1,
                TalentTiming.MAJOR,
                TalentCheckType.CONTEST,
                null,
                null,
                TalentRangeType.CLOSE,
                null,
                TalentTargetType.UNITS,
                1,
                null,
                0,
                0,
                false,
                TalentKind.COMBAT,
                TalentAttackType.MELEE_ATTACK,
                TalentUsageLimitType.UNLIMITED,
                null,
                null,
                "대결 판정치가 빠진 잘못된 특기.",
                1,
                true,
                List.of(),
                List.of()
        );

        ResponseEntity<String> response = restTemplate.exchange(
                "/api/talents",
                HttpMethod.POST,
                new HttpEntity<>(request, gm.headers()),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    @Test
    void wideAreaTalentRequiresTargetNumber() {
        RegisteredMember gm = registerGm("talent-wide-area-invalid");
        TalentRequest request = new TalentRequest(
                "BROKEN_WIDE_AREA",
                "깨진 광범위 특기",
                TalentEntryType.STANDARD,
                1,
                TalentTiming.MAJOR,
                TalentCheckType.NONE,
                null,
                null,
                TalentRangeType.CLOSE,
                null,
                TalentTargetType.WIDE_AREA,
                null,
                TalentTargetSelection.SELECTIVE,
                0,
                0,
                false,
                TalentKind.COMBAT,
                TalentAttackType.MAGIC_ATTACK,
                TalentUsageLimitType.UNLIMITED,
                null,
                null,
                "광범위 대상 수가 빠진 잘못된 특기.",
                1,
                true,
                List.of(),
                List.of()
        );

        ResponseEntity<String> response = restTemplate.exchange(
                "/api/talents",
                HttpMethod.POST,
                new HttpEntity<>(request, gm.headers()),
                String.class
        );

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.BAD_REQUEST);
    }

    private TalentRequest contestTalentRequest(String code, String name) {
        return new TalentRequest(
                code,
                name,
                TalentEntryType.STANDARD,
                5,
                TalentTiming.MAJOR,
                TalentCheckType.CONTEST,
                TalentCheckStat.HIT,
                TalentCheckStat.DODGE,
                TalentRangeType.SQUARES,
                3,
                TalentTargetType.AREA,
                2,
                TalentTargetSelection.SELECTIVE,
                1,
                0,
                false,
                TalentKind.COMBAT,
                TalentAttackType.SPECIAL_ATTACK,
                TalentUsageLimitType.SCENE,
                TalentUsageLimitFormula.SR_PLUS_FIXED,
                1,
                "무기를 휘둘러 범위 내 적을 공격한다.",
                1,
                true,
                List.of(),
                List.of()
        );
    }

    private TalentRequest passiveTalentRequest(String code, String name) {
        return new TalentRequest(
                code,
                name,
                TalentEntryType.STANDARD,
                1,
                TalentTiming.ALWAYS,
                TalentCheckType.NONE,
                TalentCheckStat.HIT,
                TalentCheckStat.DODGE,
                TalentRangeType.WEAPON,
                3,
                TalentTargetType.SELF,
                1,
                TalentTargetSelection.SELECTIVE,
                0,
                0,
                true,
                TalentKind.GENERAL,
                TalentAttackType.NOT_ATTACK,
                TalentUsageLimitType.UNLIMITED,
                TalentUsageLimitFormula.FIXED,
                1,
                "항상 적용되는 일반 특기.",
                2,
                true,
                List.of(),
                List.of()
        );
    }

    private TalentRequest exPowerRequest(String code, String name) {
        return new TalentRequest(
                code,
                name,
                TalentEntryType.EX_POWER,
                1,
                TalentTiming.MAJOR,
                TalentCheckType.NONE,
                null,
                null,
                TalentRangeType.CLOSE,
                null,
                TalentTargetType.UNITS,
                1,
                null,
                0,
                0,
                false,
                TalentKind.COMBAT,
                TalentAttackType.MELEE_ATTACK,
                TalentUsageLimitType.UNLIMITED,
                null,
                null,
                "임시로 얻는 EX 파워.",
                1,
                true,
                List.of(),
                List.of()
        );
    }

    private TalentRequest propTalentRequest(String code, String name, UUID exPowerId) {
        return new TalentRequest(
                code,
                name,
                TalentEntryType.STANDARD,
                3,
                TalentTiming.MAJOR,
                TalentCheckType.NONE,
                null,
                null,
                TalentRangeType.SQUARES,
                2,
                TalentTargetType.AREA,
                null,
                TalentTargetSelection.INDISCRIMINATE,
                2,
                0,
                false,
                TalentKind.COMBAT,
                TalentAttackType.NOT_ATTACK,
                TalentUsageLimitType.SCENE,
                TalentUsageLimitFormula.FIXED,
                1,
                "타일에 독가스 프롭을 설치한다.",
                3,
                true,
                List.of(new TalentPropRequest(
                        "독가스",
                        2,
                        TalentPropType.TERRAIN,
                        TalentPropAttribute.MAGIC,
                        true,
                        true,
                        12,
                        10,
                        "진입한 대상에게 독 효과를 부여하는 지형 프롭.",
                        1
                )),
                List.of(exPowerId)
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

    private RegisteredMember registerAdmin(String emailPrefix) {
        RegisteredMember registered = registerPlayer(emailPrefix);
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

    private HttpEntity<MultiValueMap<String, Object>> multipart(String csv, HttpHeaders authHeaders) {
        HttpHeaders headers = new HttpHeaders();
        headers.setBearerAuth(authHeaders.getFirst(HttpHeaders.AUTHORIZATION).replace("Bearer ", ""));
        headers.setContentType(MediaType.MULTIPART_FORM_DATA);

        MultiValueMap<String, Object> body = new LinkedMultiValueMap<>();
        body.add("file", new ByteArrayResource(csv.getBytes(StandardCharsets.UTF_8)) {
            @Override
            public String getFilename() {
                return "talents.csv";
            }
        });
        return new HttpEntity<>(body, headers);
    }

    private String csvFixture() {
        return """
                name,restriction,maxSr,timing,check,target,range,cost,limit,tags,effect,flavor
                ,공통,,,,,,,,,,
                샘플 특수공격,,1,메이저,대결(명중/회피),단일,지근,헤이트 1,-,[전투] [특수공격],대상에게 피해를 준다.,
                """;
    }

    private String uniqueEmail(String prefix) {
        return prefix + "-" + UUID.randomUUID() + "@example.com";
    }

    private record RegisteredMember(AuthResponse auth, HttpHeaders headers) {
    }
}
