package com.loho.trpgconsole.talent.importer;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.loho.trpgconsole.common.exception.BusinessRuleViolationException;
import com.loho.trpgconsole.common.exception.ForbiddenException;
import com.loho.trpgconsole.common.exception.UnauthorizedException;
import com.loho.trpgconsole.member.domain.Member;
import com.loho.trpgconsole.member.domain.MemberRepository;
import com.loho.trpgconsole.member.domain.MemberRole;
import com.loho.trpgconsole.member.domain.MemberStatus;
import com.loho.trpgconsole.talent.application.TalentService;
import com.loho.trpgconsole.talent.domain.Prop;
import com.loho.trpgconsole.talent.domain.PropRepository;
import com.loho.trpgconsole.talent.domain.Talent;
import com.loho.trpgconsole.talent.domain.TalentAcquisitionRestrictionType;
import com.loho.trpgconsole.talent.domain.TalentAttackType;
import com.loho.trpgconsole.talent.domain.TalentCheckStat;
import com.loho.trpgconsole.talent.domain.TalentCheckType;
import com.loho.trpgconsole.talent.domain.TalentEntryType;
import com.loho.trpgconsole.talent.domain.TalentKind;
import com.loho.trpgconsole.talent.domain.TalentPropAttribute;
import com.loho.trpgconsole.talent.domain.TalentPropType;
import com.loho.trpgconsole.talent.domain.TalentRangeType;
import com.loho.trpgconsole.talent.domain.TalentRepository;
import com.loho.trpgconsole.talent.domain.TalentTargetSelection;
import com.loho.trpgconsole.talent.domain.TalentTargetType;
import com.loho.trpgconsole.talent.domain.TalentTiming;
import com.loho.trpgconsole.talent.domain.TalentUsageLimitFormula;
import com.loho.trpgconsole.talent.domain.TalentUsageLimitType;
import com.loho.trpgconsole.talent.importer.TalentCsvDryRunReporter.DryRunResult;
import com.loho.trpgconsole.talent.presentation.TalentAcquisitionRestrictionRequest;
import com.loho.trpgconsole.talent.presentation.TalentImportPreviewResponse;
import com.loho.trpgconsole.talent.presentation.TalentImportResultResponse;
import com.loho.trpgconsole.talent.presentation.TalentPropRequest;
import com.loho.trpgconsole.talent.presentation.TalentRequest;

@Service
public class TalentCsvImportService {

    private static final String[] HEADERS = {
            "name",
            "restriction",
            "maxSr",
            "timing",
            "check",
            "target",
            "range",
            "cost",
            "limit",
            "tags",
            "effect",
            "flavor"
    };

    private static final Map<String, TalentTiming> TIMING_MAP = Map.ofEntries(
            Map.entry("항상", TalentTiming.ALWAYS),
            Map.entry("본문", TalentTiming.TEXT),
            Map.entry("행동", TalentTiming.ACTION),
            Map.entry("브리핑", TalentTiming.BRIEFING),
            Map.entry("프리플레이", TalentTiming.PRE_PLAY),
            Map.entry("이니셔티브", TalentTiming.INITIATIVE),
            Map.entry("셋업", TalentTiming.SETUP),
            Map.entry("무브", TalentTiming.MOVE),
            Map.entry("마이너", TalentTiming.MINOR),
            Map.entry("메이저", TalentTiming.MAJOR),
            Map.entry("클린업", TalentTiming.CLEANUP),
            Map.entry("판정 직전", TalentTiming.BEFORE_CHECK),
            Map.entry("판정 직후", TalentTiming.AFTER_CHECK),
            Map.entry("데미지 롤", TalentTiming.DAMAGE_ROLL),
            Map.entry("데미지 적용 직전", TalentTiming.BEFORE_DAMAGE_APPLY),
            Map.entry("데미지 적용 직후", TalentTiming.AFTER_DAMAGE_APPLY),
            Map.entry("인스턴트", TalentTiming.INSTANT),
            Map.entry("레스트타임", TalentTiming.REST_TIME)
    );

    private static final Map<String, TalentCheckStat> STAT_MAP = Map.ofEntries(
            Map.entry("명중", TalentCheckStat.HIT),
            Map.entry("회피", TalentCheckStat.DODGE),
            Map.entry("저항", TalentCheckStat.RESISTANCE),
            Map.entry("운동", TalentCheckStat.ATHLETICS),
            Map.entry("내구", TalentCheckStat.ENDURANCE),
            Map.entry("해제", TalentCheckStat.DISPEL),
            Map.entry("조작", TalentCheckStat.OPERATE),
            Map.entry("지각", TalentCheckStat.PERCEPTION),
            Map.entry("교섭", TalentCheckStat.NEGOTIATION),
            Map.entry("해석", TalentCheckStat.ANALYSIS),
            Map.entry("지식", TalentCheckStat.KNOWLEDGE),
            Map.entry("식별난이도", TalentCheckStat.IDENTIFICATION_DIFFICULTY),
            Map.entry("본문", TalentCheckStat.TEXT)
    );

    private static final Map<String, RestrictionMapping> SECTION_MAP = Map.ofEntries(
            Map.entry("공통", new RestrictionMapping(TalentAcquisitionRestrictionType.COMMON, null)),
            Map.entry("전사직", new RestrictionMapping(TalentAcquisitionRestrictionType.ARCHETYPE, "WARRIOR")),
            Map.entry("회복직", new RestrictionMapping(TalentAcquisitionRestrictionType.ARCHETYPE, "HEALER")),
            Map.entry("무기공격직", new RestrictionMapping(TalentAcquisitionRestrictionType.ARCHETYPE, "WEAPON_ATTACKER")),
            Map.entry("마법공격직", new RestrictionMapping(TalentAcquisitionRestrictionType.ARCHETYPE, "MAGIC_ATTACKER")),
            Map.entry("가디언", new RestrictionMapping(TalentAcquisitionRestrictionType.MAIN_CLASS, "GUARDIAN")),
            Map.entry("사무라이", new RestrictionMapping(TalentAcquisitionRestrictionType.MAIN_CLASS, "SAMURAI")),
            Map.entry("몽크", new RestrictionMapping(TalentAcquisitionRestrictionType.MAIN_CLASS, "MONK")),
            Map.entry("클레릭", new RestrictionMapping(TalentAcquisitionRestrictionType.MAIN_CLASS, "CLERIC")),
            Map.entry("칸나기", new RestrictionMapping(TalentAcquisitionRestrictionType.MAIN_CLASS, "KANNAGI")),
            Map.entry("드루이드", new RestrictionMapping(TalentAcquisitionRestrictionType.MAIN_CLASS, "DRUID")),
            Map.entry("어새신", new RestrictionMapping(TalentAcquisitionRestrictionType.MAIN_CLASS, "ASSASSIN")),
            Map.entry("스워시버클러", new RestrictionMapping(TalentAcquisitionRestrictionType.MAIN_CLASS, "SWASHBUCKLER")),
            Map.entry("바드", new RestrictionMapping(TalentAcquisitionRestrictionType.MAIN_CLASS, "BARD")),
            Map.entry("소서러", new RestrictionMapping(TalentAcquisitionRestrictionType.MAIN_CLASS, "SORCERER")),
            Map.entry("서머너", new RestrictionMapping(TalentAcquisitionRestrictionType.MAIN_CLASS, "SUMMONER")),
            Map.entry("인챈터", new RestrictionMapping(TalentAcquisitionRestrictionType.MAIN_CLASS, "ENCHANTER")),
            Map.entry("휴먼", new RestrictionMapping(TalentAcquisitionRestrictionType.RACE, "HUMAN")),
            Map.entry("엘프", new RestrictionMapping(TalentAcquisitionRestrictionType.RACE, "ELF")),
            Map.entry("드워프", new RestrictionMapping(TalentAcquisitionRestrictionType.RACE, "DWARF")),
            Map.entry("하프알브", new RestrictionMapping(TalentAcquisitionRestrictionType.RACE, "HALF_ALV")),
            Map.entry("묘인족", new RestrictionMapping(TalentAcquisitionRestrictionType.RACE, "CAT_FOLK")),
            Map.entry("낭아족", new RestrictionMapping(TalentAcquisitionRestrictionType.RACE, "WOLF_FANG")),
            Map.entry("호미족", new RestrictionMapping(TalentAcquisitionRestrictionType.RACE, "FOX_TAIL")),
            Map.entry("법의족", new RestrictionMapping(TalentAcquisitionRestrictionType.RACE, "RITIAN"))
    );

    private static final Pattern TAG = Pattern.compile("\\[([^\\]]+)]");
    private static final Pattern CHECK_DETAIL = Pattern.compile("^\\s*(대결|기본)\\s*\\((.+)/(.+)\\)\\s*$");
    private static final Pattern STAT_WITH_MODIFIER = Pattern.compile("^([^+]+?)(\\+.+)$");
    private static final Pattern NUMBERED_UNITS = Pattern.compile("^(\\d+)체$");
    private static final Pattern FORMULA_UNITS = Pattern.compile("^\\[([^]]+)]체$");
    private static final Pattern AREA_TARGET = Pattern.compile("^범위\\((선택|무차별)\\)$");
    private static final Pattern WIDE_AREA_TARGET = Pattern.compile("^광범위\\s*(\\d+)\\s*\\((선택|무차별)\\)$");
    private static final Pattern LINE_TARGET = Pattern.compile("^직선\\s*(\\d+)\\s*\\((선택|무차별)\\)$");
    private static final Pattern NUMBERED_SQUARES = Pattern.compile("^(\\d+)[sS]q$");
    private static final Pattern FORMULA_SQUARES = Pattern.compile("^\\[([^]]+)][sS]q$");
    private static final Pattern HATE_COST = Pattern.compile("헤이트\\s*(\\d+)");
    private static final Pattern FATE_COST = Pattern.compile("인과력\\s*(\\d+)");
    private static final Pattern USAGE_LIMIT = Pattern.compile("^(시나리오|장면|라운드)\\s*(.+?)(?:회|번)$");
    private static final Pattern PROP_REFERENCE = Pattern.compile("프롭\\s*【([^】]+)】");
    private static final Pattern QUOTED_TALENT = Pattern.compile("[《〈<]([^》〉>]+)[》〉>]");

    private final TalentService talentService;
    private final TalentRepository talentRepository;
    private final PropRepository propRepository;
    private final MemberRepository memberRepository;

    public TalentCsvImportService(
            TalentService talentService,
            TalentRepository talentRepository,
            PropRepository propRepository,
            MemberRepository memberRepository
    ) {
        this.talentService = talentService;
        this.talentRepository = talentRepository;
        this.propRepository = propRepository;
        this.memberRepository = memberRepository;
    }

    public TalentImportPreviewResponse dryRun(MultipartFile file) {
        return withTempCsv(file, path -> TalentImportPreviewResponse.from(TalentCsvDryRunReporter.inspect(path)));
    }

    @Transactional
    public TalentImportResultResponse importCsv(UUID requesterId, MultipartFile file) {
        ensureAdmin(requesterId);
        return withTempCsv(file, path -> {
            DryRunResult dryRun = TalentCsvDryRunReporter.inspect(path);
            if (dryRun.issueCount() > 0) {
                throw new BusinessRuleViolationException("dry-run issues must be resolved before import");
            }

            ParsedCsv parsed = parse(path);
            Map<String, PropCandidate> propsByName = new LinkedHashMap<>();
            int createdProps = 0;
            int updatedProps = 0;
            for (PropCandidate propCandidate : parsed.props()) {
                propsByName.put(propCandidate.name(), propCandidate);
                if (upsertProp(propCandidate)) {
                    createdProps++;
                } else {
                    updatedProps++;
                }
            }

            Map<String, TalentRequest> baseRequests = new LinkedHashMap<>();
            int createdTalents = 0;
            int updatedTalents = 0;
            for (TalentRow row : parsed.talents()) {
                TalentRequest request = toTalentRequest(row, propsByName, List.of());
                baseRequests.put(row.name(), request);
                if (upsertTalent(requesterId, request)) {
                    createdTalents++;
                } else {
                    updatedTalents++;
                }
            }

            int grantedExPowerLinks = 0;
            for (TalentRow row : parsed.talents()) {
                List<UUID> grantedIds = row.exPowerNames().stream()
                        .map(baseRequests::get)
                        .filter(request -> request != null && request.entryType() == TalentEntryType.EX_POWER)
                        .map(request -> talentRepository.findByCode(request.code()).map(Talent::getId))
                        .flatMap(Optional::stream)
                        .toList();
                if (!grantedIds.isEmpty()) {
                    TalentRequest request = toTalentRequest(row, propsByName, grantedIds);
                    upsertTalent(requesterId, request);
                    grantedExPowerLinks += grantedIds.size();
                }
            }

            return TalentImportResultResponse.from(
                    dryRun,
                    createdTalents,
                    updatedTalents,
                    createdProps,
                    updatedProps,
                    parsed.propRelationCount(),
                    grantedExPowerLinks
            );
        });
    }

    private boolean upsertTalent(UUID requesterId, TalentRequest request) {
        Optional<Talent> existing = talentRepository.findByCode(request.code());
        if (existing.isPresent()) {
            talentService.updateTalent(requesterId, existing.get().getId(), request);
            return false;
        }
        talentService.createTalent(requesterId, request);
        return true;
    }

    private boolean upsertProp(PropCandidate candidate) {
        Optional<Prop> existing = propRepository.findByCode(candidate.code());
        if (existing.isPresent()) {
            existing.get().update(
                    candidate.code(),
                    candidate.name(),
                    null,
                    candidate.propType(),
                    candidate.attribute(),
                    false,
                    candidate.trap(),
                    null,
                    null,
                    candidate.description(),
                    candidate.displayOrder(),
                    true
            );
            return false;
        }

        propRepository.save(Prop.create(
                candidate.code(),
                candidate.name(),
                null,
                candidate.propType(),
                candidate.attribute(),
                false,
                candidate.trap(),
                null,
                null,
                candidate.description(),
                candidate.displayOrder(),
                true
        ));
        return true;
    }

    private ParsedCsv parse(Path path) throws IOException {
        List<PropCandidate> props = new ArrayList<>();
        List<TalentRow> talents = new ArrayList<>();
        String currentSection = null;
        int propRelationCount = 0;

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader(HEADERS)
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(false)
                .build();

        try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8);
                CSVParser parser = format.parse(reader)) {
            for (CSVRecord record : parser) {
                CsvRow row = CsvRow.from(record);
                if (row.isEmpty()) {
                    continue;
                }
                if (row.isSectionHeader()) {
                    currentSection = row.restriction();
                    continue;
                }
                if (row.name().isBlank()) {
                    continue;
                }
                if (row.isPropMaster()) {
                    props.add(toPropCandidate(row, props.size() + 1));
                    continue;
                }
                TalentRow talentRow = toTalentRow(row, currentSection, talents.size() + 1);
                propRelationCount += talentRow.propNames().size();
                talents.add(talentRow);
            }
        }

        return new ParsedCsv(props, talents, propRelationCount);
    }

    private TalentRequest toTalentRequest(
            TalentRow row,
            Map<String, PropCandidate> propsByName,
            List<UUID> grantedExPowerIds
    ) {
        CheckValue check = parseCheck(row.check());
        RangeValue range = parseRange(row.range());
        TargetValue target = parseTarget(row.target());
        CostValue cost = parseCost(row.cost());
        UsageLimitValue usageLimit = parseUsageLimit(row.limit());

        return new TalentRequest(
                row.code(),
                row.name(),
                row.entryType(),
                row.maxSr(),
                parseTiming(row.timing()),
                rawOrNull(row.timing()),
                check.checkType(),
                rawOrNull(row.check()),
                check.myStat(),
                check.myModifier(),
                check.opponentStat(),
                check.opponentModifier(),
                range.rangeType(),
                rawOrNull(row.range()),
                range.rangeSquares(),
                range.rangeFormula(),
                target.targetType(),
                rawOrNull(row.target()),
                target.targetNumber(),
                target.targetFormula(),
                target.targetSelection(),
                cost.hateCost(),
                cost.fateCost(),
                rawOrNull(row.cost()),
                row.tags().contains("훈련"),
                row.tags().contains("전투") ? TalentKind.COMBAT : TalentKind.GENERAL,
                resolveAttackType(row.tags()),
                usageLimit.usageLimitType(),
                usageLimit.usageLimitFormula(),
                usageLimit.usageLimitNumber(),
                rawOrNull(row.limit()),
                row.description(),
                row.displayOrder(),
                true,
                new ArrayList<>(row.tags()),
                List.of(toRestriction(row.section(), row.restriction())),
                toPropRequests(row, propsByName),
                grantedExPowerIds
        );
    }

    private List<TalentPropRequest> toPropRequests(TalentRow row, Map<String, PropCandidate> propsByName) {
        List<TalentPropRequest> requests = new ArrayList<>();
        for (String propName : row.propNames()) {
            PropCandidate prop = propsByName.get(propName);
            if (prop == null) {
                continue;
            }
            requests.add(new TalentPropRequest(
                    prop.code(),
                    prop.name(),
                    null,
                    "본문",
                    prop.propType(),
                    prop.attribute(),
                    false,
                    prop.trap(),
                    null,
                    null,
                    prop.description(),
                    "프롭 【" + prop.name() + "】",
                    requests.size() + 1
            ));
        }
        return requests;
    }

    private TalentAcquisitionRestrictionRequest toRestriction(String section, String restrictionText) {
        String text = section == null || section.isBlank() ? restrictionText : section;
        if (text == null || text.isBlank()) {
            return new TalentAcquisitionRestrictionRequest(
                    TalentAcquisitionRestrictionType.TEXT,
                    null,
                    "임의",
                    "임의",
                    1
            );
        }

        RestrictionMapping mapping = SECTION_MAP.get(text);
        if (mapping == null) {
            return new TalentAcquisitionRestrictionRequest(
                    TalentAcquisitionRestrictionType.TEXT,
                    null,
                    text,
                    text,
                    1
            );
        }
        return new TalentAcquisitionRestrictionRequest(
                mapping.type(),
                mapping.referenceCode(),
                text,
                text,
                1
        );
    }

    private PropCandidate toPropCandidate(CsvRow row, int displayOrder) {
        Set<String> tags = row.tags();
        TalentPropType propType = TalentPropType.TERRAIN;
        if (tags.contains("공간")) {
            propType = TalentPropType.SPACE;
        } else if (tags.contains("오브젝트")) {
            propType = TalentPropType.OBJECT;
        } else if (tags.contains("벽")) {
            propType = TalentPropType.WALL;
        }

        TalentPropAttribute attribute = TalentPropAttribute.NATURAL;
        if (tags.contains("마법")) {
            attribute = TalentPropAttribute.MAGIC;
        } else if (tags.contains("기계")) {
            attribute = TalentPropAttribute.MACHINE;
        }

        return new PropCandidate(
                codeFor("PROP", row.name()),
                row.name(),
                propType,
                attribute,
                tags.contains("트랩"),
                row.effect(),
                displayOrder
        );
    }

    private TalentRow toTalentRow(CsvRow row, String currentSection, int displayOrder) {
        Set<String> tags = row.tags();
        List<String> propNames = findPropNames(row.effect());
        List<String> exPowerNames = row.effect().contains("EX파워")
                ? findQuotedNames(row.effect())
                : List.of();
        return new TalentRow(
                codeFor("TALENT", row.name()),
                row.name(),
                row.restriction(),
                currentSection,
                tags.contains("EX파워") || "EX 파워".equals(row.restriction())
                        ? TalentEntryType.EX_POWER
                        : TalentEntryType.STANDARD,
                parseMaxSr(row.maxSr()),
                row.timing(),
                row.check(),
                row.target(),
                row.range(),
                row.cost(),
                row.limit(),
                tags,
                combineDescription(row.effect(), row.flavor()),
                propNames,
                exPowerNames,
                displayOrder
        );
    }

    private TalentTiming parseTiming(String value) {
        TalentTiming timing = TIMING_MAP.get(clean(value));
        if (timing == null) {
            throw new BusinessRuleViolationException("unmapped timing: " + value);
        }
        return timing;
    }

    private CheckValue parseCheck(String value) {
        String compact = clean(value).replace(" ", "");
        if (Set.of("판정없음", "없음").contains(compact)) {
            return new CheckValue(TalentCheckType.NONE, null, null, null, null);
        }
        if ("자동성공".equals(compact)) {
            return new CheckValue(TalentCheckType.AUTOMATIC_SUCCESS, null, null, null, null);
        }
        if ("본문".equals(compact)) {
            return new CheckValue(TalentCheckType.TEXT, null, null, null, null);
        }

        Matcher matcher = CHECK_DETAIL.matcher(value);
        if (!matcher.matches()) {
            throw new BusinessRuleViolationException("unmapped check: " + value);
        }

        StatValue left = parseStat(matcher.group(2));
        StatValue right = parseStat(matcher.group(3));
        TalentCheckType checkType = "기본".equals(matcher.group(1))
                ? TalentCheckType.BASIC
                : TalentCheckType.CONTEST;
        return new CheckValue(checkType, left.stat(), left.modifier(), right.stat(), right.modifier());
    }

    private StatValue parseStat(String value) {
        String trimmed = clean(value);
        TalentCheckStat direct = STAT_MAP.get(trimmed);
        if (direct != null) {
            return new StatValue(direct, null);
        }
        if (trimmed.matches("\\d+")) {
            return new StatValue(null, trimmed);
        }
        Matcher matcher = STAT_WITH_MODIFIER.matcher(trimmed);
        if (!matcher.matches()) {
            throw new BusinessRuleViolationException("unmapped check stat: " + value);
        }
        TalentCheckStat stat = STAT_MAP.get(clean(matcher.group(1)));
        if (stat == null) {
            throw new BusinessRuleViolationException("unmapped check stat: " + value);
        }
        return new StatValue(stat, matcher.group(2));
    }

    private RangeValue parseRange(String value) {
        String compact = clean(value).replace(" ", "");
        if ("무기".equals(compact)) {
            return new RangeValue(TalentRangeType.WEAPON, null, null);
        }
        if ("지근".equals(compact)) {
            return new RangeValue(TalentRangeType.CLOSE, null, null);
        }
        if ("본문".equals(compact)) {
            return new RangeValue(TalentRangeType.TEXT, null, null);
        }
        Matcher numbered = NUMBERED_SQUARES.matcher(compact);
        if (numbered.matches()) {
            return new RangeValue(TalentRangeType.SQUARES, Integer.parseInt(numbered.group(1)), null);
        }
        Matcher formula = FORMULA_SQUARES.matcher(compact);
        if (formula.matches()) {
            return new RangeValue(TalentRangeType.SQUARES, null, formula.group(1));
        }
        throw new BusinessRuleViolationException("unmapped range: " + value);
    }

    private TargetValue parseTarget(String value) {
        String compact = clean(value).replace(" ", "");
        if ("자신".equals(compact)) {
            return new TargetValue(TalentTargetType.SELF, null, null, null);
        }
        if ("단일".equals(compact)) {
            return new TargetValue(TalentTargetType.UNITS, 1, null, null);
        }
        if ("본문".equals(compact)) {
            return new TargetValue(TalentTargetType.TEXT, null, null, null);
        }
        Matcher units = NUMBERED_UNITS.matcher(compact);
        if (units.matches()) {
            return new TargetValue(TalentTargetType.UNITS, Integer.parseInt(units.group(1)), null, null);
        }
        Matcher formulaUnits = FORMULA_UNITS.matcher(compact);
        if (formulaUnits.matches()) {
            return new TargetValue(TalentTargetType.UNITS, null, formulaUnits.group(1), null);
        }
        Matcher area = AREA_TARGET.matcher(compact);
        if (area.matches()) {
            return new TargetValue(TalentTargetType.AREA, null, null, selection(area.group(1)));
        }
        Matcher wideArea = WIDE_AREA_TARGET.matcher(compact);
        if (wideArea.matches()) {
            return new TargetValue(
                    TalentTargetType.WIDE_AREA,
                    Integer.parseInt(wideArea.group(1)),
                    null,
                    selection(wideArea.group(2))
            );
        }
        Matcher line = LINE_TARGET.matcher(compact);
        if (line.matches()) {
            return new TargetValue(
                    TalentTargetType.LINE,
                    Integer.parseInt(line.group(1)),
                    null,
                    selection(line.group(2))
            );
        }
        throw new BusinessRuleViolationException("unmapped target: " + value);
    }

    private CostValue parseCost(String value) {
        String trimmed = clean(value);
        if (trimmed.isBlank() || "-".equals(trimmed) || "본문".equals(trimmed)) {
            return new CostValue(0, 0);
        }
        int hate = 0;
        int fate = 0;
        Matcher hateMatcher = HATE_COST.matcher(trimmed);
        if (hateMatcher.find()) {
            hate = Integer.parseInt(hateMatcher.group(1));
        }
        Matcher fateMatcher = FATE_COST.matcher(trimmed);
        if (fateMatcher.find()) {
            fate = Integer.parseInt(fateMatcher.group(1));
        }
        if (hate == 0 && fate == 0) {
            throw new BusinessRuleViolationException("unmapped cost: " + value);
        }
        return new CostValue(hate, fate);
    }

    private UsageLimitValue parseUsageLimit(String value) {
        String trimmed = clean(value);
        if (trimmed.isBlank() || "-".equals(trimmed)) {
            return new UsageLimitValue(TalentUsageLimitType.UNLIMITED, null, null);
        }
        Matcher matcher = USAGE_LIMIT.matcher(trimmed);
        if (!matcher.matches()) {
            throw new BusinessRuleViolationException("unmapped usage limit: " + value);
        }
        TalentUsageLimitType type = switch (matcher.group(1)) {
            case "시나리오" -> TalentUsageLimitType.SCENARIO;
            case "장면" -> TalentUsageLimitType.SCENE;
            case "라운드" -> TalentUsageLimitType.ROUND;
            default -> throw new BusinessRuleViolationException("unmapped usage limit type: " + value);
        };

        String formula = matcher.group(2)
                .replace("[", "")
                .replace("]", "")
                .replace(" ", "")
                .toUpperCase(Locale.ROOT);
        if (formula.matches("\\d+")) {
            return new UsageLimitValue(type, TalentUsageLimitFormula.FIXED, Integer.parseInt(formula));
        }
        if ("SR".equals(formula)) {
            return new UsageLimitValue(type, TalentUsageLimitFormula.SR, null);
        }
        Matcher plus = Pattern.compile("^SR\\+(\\d+)$").matcher(formula);
        if (plus.matches()) {
            return new UsageLimitValue(type, TalentUsageLimitFormula.SR_PLUS_FIXED, Integer.parseInt(plus.group(1)));
        }
        Matcher times = Pattern.compile("^SR[×X*](\\d+)$").matcher(formula);
        if (times.matches()) {
            return new UsageLimitValue(type, TalentUsageLimitFormula.SR_TIMES_FIXED, Integer.parseInt(times.group(1)));
        }
        throw new BusinessRuleViolationException("unmapped usage limit formula: " + value);
    }

    private TalentTargetSelection selection(String value) {
        return "무차별".equals(value)
                ? TalentTargetSelection.INDISCRIMINATE
                : TalentTargetSelection.SELECTIVE;
    }

    private TalentAttackType resolveAttackType(Set<String> tags) {
        if (tags.contains("특수공격")) {
            return TalentAttackType.SPECIAL_ATTACK;
        }
        if (tags.contains("마법공격")) {
            return TalentAttackType.MAGIC_ATTACK;
        }
        if (tags.contains("사격공격")) {
            return TalentAttackType.SHOOTING_ATTACK;
        }
        if (tags.contains("무기공격")) {
            return TalentAttackType.WEAPON_ATTACK;
        }
        if (tags.contains("백병공격")) {
            return TalentAttackType.MELEE_ATTACK;
        }
        return TalentAttackType.NOT_ATTACK;
    }

    private int parseMaxSr(String value) {
        String trimmed = clean(value);
        if (trimmed.isBlank()) {
            return 1;
        }
        return Integer.parseInt(trimmed);
    }

    private List<String> findPropNames(String effect) {
        Set<String> names = new LinkedHashSet<>();
        Matcher matcher = PROP_REFERENCE.matcher(effect);
        while (matcher.find()) {
            names.add(clean(matcher.group(1)));
        }
        return new ArrayList<>(names);
    }

    private List<String> findQuotedNames(String effect) {
        Set<String> names = new LinkedHashSet<>();
        Matcher matcher = QUOTED_TALENT.matcher(effect);
        while (matcher.find()) {
            names.add(clean(matcher.group(1)));
        }
        return new ArrayList<>(names);
    }

    private String combineDescription(String effect, String flavor) {
        String cleanedEffect = clean(effect);
        String cleanedFlavor = clean(flavor);
        if (cleanedFlavor.isBlank()) {
            return cleanedEffect;
        }
        return cleanedEffect + "\n\n" + cleanedFlavor;
    }

    private String rawOrNull(String value) {
        String cleaned = clean(value);
        return cleaned.isBlank() ? null : cleaned;
    }

    private <T> T withTempCsv(MultipartFile file, TempCsvCallback<T> callback) {
        validateCsvFile(file);
        Path tempFile = null;
        try {
            tempFile = Files.createTempFile("talent-import-", ".csv");
            Files.copy(file.getInputStream(), tempFile, StandardCopyOption.REPLACE_EXISTING);
            return callback.run(tempFile);
        } catch (IOException exception) {
            throw new BusinessRuleViolationException("failed to read talent csv");
        } finally {
            if (tempFile != null) {
                try {
                    Files.deleteIfExists(tempFile);
                } catch (IOException ignored) {
                    // Best effort cleanup for an operator-only import helper.
                }
            }
        }
    }

    private void validateCsvFile(MultipartFile file) {
        if (file == null || file.isEmpty()) {
            throw new BusinessRuleViolationException("csv file is required");
        }
        String filename = file.getOriginalFilename();
        if (filename != null && !filename.isBlank() && !filename.toLowerCase(Locale.ROOT).endsWith(".csv")) {
            throw new BusinessRuleViolationException("csv file must have .csv extension");
        }
    }

    private void ensureAdmin(UUID requesterId) {
        Member requester = memberRepository.findById(requesterId)
                .orElseThrow(() -> new UnauthorizedException("member not found"));
        if (requester.getStatus() != MemberStatus.ACTIVE) {
            throw new UnauthorizedException("member is not active");
        }
        if (requester.getRole() != MemberRole.ADMIN) {
            throw new ForbiddenException("admin role is required");
        }
    }

    private String codeFor(String prefix, String name) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(clean(name).getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder(prefix).append('_');
            for (int index = 0; index < 8; index++) {
                builder.append(String.format(Locale.ROOT, "%02X", hash[index]));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private String clean(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace('\u00A0', ' ')
                .replace("\u200B", "")
                .strip();
    }

    @FunctionalInterface
    private interface TempCsvCallback<T> {
        T run(Path path) throws IOException;
    }

    private record RestrictionMapping(TalentAcquisitionRestrictionType type, String referenceCode) {
    }

    private record ParsedCsv(List<PropCandidate> props, List<TalentRow> talents, int propRelationCount) {
    }

    private record PropCandidate(
            String code,
            String name,
            TalentPropType propType,
            TalentPropAttribute attribute,
            boolean trap,
            String description,
            int displayOrder
    ) {
    }

    private record TalentRow(
            String code,
            String name,
            String restriction,
            String section,
            TalentEntryType entryType,
            int maxSr,
            String timing,
            String check,
            String target,
            String range,
            String cost,
            String limit,
            Set<String> tags,
            String description,
            List<String> propNames,
            List<String> exPowerNames,
            int displayOrder
    ) {
    }

    private record CheckValue(
            TalentCheckType checkType,
            TalentCheckStat myStat,
            String myModifier,
            TalentCheckStat opponentStat,
            String opponentModifier
    ) {
    }

    private record StatValue(TalentCheckStat stat, String modifier) {
    }

    private record RangeValue(TalentRangeType rangeType, Integer rangeSquares, String rangeFormula) {
    }

    private record TargetValue(
            TalentTargetType targetType,
            Integer targetNumber,
            String targetFormula,
            TalentTargetSelection targetSelection
    ) {
    }

    private record CostValue(int hateCost, int fateCost) {
    }

    private record UsageLimitValue(
            TalentUsageLimitType usageLimitType,
            TalentUsageLimitFormula usageLimitFormula,
            Integer usageLimitNumber
    ) {
    }

    private record CsvRow(
            long recordNumber,
            String name,
            String restriction,
            String maxSr,
            String timing,
            String check,
            String target,
            String range,
            String cost,
            String limit,
            String tagText,
            String effect,
            String flavor
    ) {

        private static CsvRow from(CSVRecord record) {
            return new CsvRow(
                    record.getRecordNumber(),
                    cleanStatic(record.get("name")),
                    cleanStatic(record.get("restriction")),
                    cleanStatic(record.get("maxSr")),
                    cleanStatic(record.get("timing")),
                    cleanStatic(record.get("check")),
                    cleanStatic(record.get("target")),
                    cleanStatic(record.get("range")),
                    cleanStatic(record.get("cost")),
                    cleanStatic(record.get("limit")),
                    cleanStatic(record.get("tags")),
                    cleanStatic(record.get("effect")),
                    cleanStatic(record.get("flavor"))
            );
        }

        private boolean isEmpty() {
            return List.of(name, restriction, maxSr, timing, check, target, range, cost, limit, tagText, effect, flavor)
                    .stream()
                    .allMatch(String::isBlank);
        }

        private boolean isSectionHeader() {
            return name.isBlank()
                    && !restriction.isBlank()
                    && maxSr.isBlank()
                    && timing.isBlank()
                    && check.isBlank()
                    && target.isBlank()
                    && range.isBlank()
                    && cost.isBlank()
                    && limit.isBlank()
                    && tagText.isBlank()
                    && effect.isBlank()
                    && flavor.isBlank();
        }

        private boolean isPropMaster() {
            return maxSr.isBlank()
                    && timing.isBlank()
                    && check.isBlank()
                    && target.isBlank()
                    && range.isBlank()
                    && cost.isBlank()
                    && limit.isBlank()
                    && tags().stream().anyMatch(tag -> Set.of("지형", "공간", "오브젝트", "벽", "트랩").contains(tag));
        }

        private Set<String> tags() {
            Matcher matcher = TAG.matcher(tagText);
            Set<String> tags = new LinkedHashSet<>();
            while (matcher.find()) {
                tags.add(cleanStatic(matcher.group(1)));
            }
            return tags;
        }

        private static String cleanStatic(String value) {
            if (value == null) {
                return "";
            }
            return value
                    .replace('\u00A0', ' ')
                    .replace("\u200B", "")
                    .strip();
        }
    }
}
