package com.loho.trpgconsole.talent.importer;

import java.io.IOException;
import java.io.Reader;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

public final class TalentCsvDryRunReporter {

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

    private static final Map<String, String> TIMING_MAP = orderedMap(Map.ofEntries(
            Map.entry("항상", "ALWAYS"),
            Map.entry("본문", "TEXT"),
            Map.entry("행동", "ACTION"),
            Map.entry("브리핑", "BRIEFING"),
            Map.entry("프리플레이", "PRE_PLAY"),
            Map.entry("이니셔티브", "INITIATIVE"),
            Map.entry("셋업", "SETUP"),
            Map.entry("무브", "MOVE"),
            Map.entry("마이너", "MINOR"),
            Map.entry("메이저", "MAJOR"),
            Map.entry("클린업", "CLEANUP"),
            Map.entry("판정 직전", "BEFORE_CHECK"),
            Map.entry("판정 직후", "AFTER_CHECK"),
            Map.entry("데미지 롤", "DAMAGE_ROLL"),
            Map.entry("데미지 적용 직전", "BEFORE_DAMAGE_APPLY"),
            Map.entry("데미지 적용 직후", "AFTER_DAMAGE_APPLY"),
            Map.entry("인스턴트", "INSTANT"),
            Map.entry("레스트타임", "REST_TIME")
    ));

    private static final Map<String, RestrictionMapping> SECTION_MAP = orderedMap(Map.ofEntries(
            Map.entry("공통", new RestrictionMapping("COMMON", null)),
            Map.entry("전사직", new RestrictionMapping("ARCHETYPE", "WARRIOR")),
            Map.entry("회복직", new RestrictionMapping("ARCHETYPE", "HEALER")),
            Map.entry("무기공격직", new RestrictionMapping("ARCHETYPE", "WEAPON_ATTACKER")),
            Map.entry("마법공격직", new RestrictionMapping("ARCHETYPE", "MAGIC_ATTACKER")),
            Map.entry("가디언", new RestrictionMapping("MAIN_CLASS", "GUARDIAN")),
            Map.entry("사무라이", new RestrictionMapping("MAIN_CLASS", "SAMURAI")),
            Map.entry("몽크", new RestrictionMapping("MAIN_CLASS", "MONK")),
            Map.entry("클레릭", new RestrictionMapping("MAIN_CLASS", "CLERIC")),
            Map.entry("칸나기", new RestrictionMapping("MAIN_CLASS", "KANNAGI")),
            Map.entry("드루이드", new RestrictionMapping("MAIN_CLASS", "DRUID")),
            Map.entry("어새신", new RestrictionMapping("MAIN_CLASS", "ASSASSIN")),
            Map.entry("스워시버클러", new RestrictionMapping("MAIN_CLASS", "SWASHBUCKLER")),
            Map.entry("바드", new RestrictionMapping("MAIN_CLASS", "BARD")),
            Map.entry("소서러", new RestrictionMapping("MAIN_CLASS", "SORCERER")),
            Map.entry("서머너", new RestrictionMapping("MAIN_CLASS", "SUMMONER")),
            Map.entry("인챈터", new RestrictionMapping("MAIN_CLASS", "ENCHANTER")),
            Map.entry("휴먼", new RestrictionMapping("RACE", "HUMAN")),
            Map.entry("엘프", new RestrictionMapping("RACE", "ELF")),
            Map.entry("드워프", new RestrictionMapping("RACE", "DWARF")),
            Map.entry("하프알브", new RestrictionMapping("RACE", "HALF_ALV")),
            Map.entry("묘인족", new RestrictionMapping("RACE", "CAT_FOLK")),
            Map.entry("낭아족", new RestrictionMapping("RACE", "WOLF_FANG")),
            Map.entry("호미족", new RestrictionMapping("RACE", "FOX_TAIL")),
            Map.entry("법의족", new RestrictionMapping("RACE", "RITIAN"))
    ));

    private static final Map<String, String> STAT_MAP = orderedMap(Map.ofEntries(
            Map.entry("명중", "HIT"),
            Map.entry("회피", "DODGE"),
            Map.entry("저항", "RESISTANCE"),
            Map.entry("운동", "ATHLETICS"),
            Map.entry("내구", "ENDURANCE"),
            Map.entry("해제", "DISPEL"),
            Map.entry("조작", "OPERATE"),
            Map.entry("지각", "PERCEPTION"),
            Map.entry("교섭", "NEGOTIATION"),
            Map.entry("해석", "ANALYSIS"),
            Map.entry("지식", "KNOWLEDGE"),
            Map.entry("식별난이도", "IDENTIFICATION_DIFFICULTY"),
            Map.entry("본문", "TEXT")
    ));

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
    private static final Pattern TAG = Pattern.compile("\\[([^\\]]+)]");
    private static final Pattern PROP_REFERENCE = Pattern.compile("프롭\\s*【([^】]+)】");
    private static final Pattern QUOTED_TALENT = Pattern.compile("[《〈<]([^》〉>]+)[》〉>]");

    private TalentCsvDryRunReporter() {
    }

    public static void main(String[] args) throws IOException {
        if (args.length != 2) {
            throw new IllegalArgumentException("Usage: TalentCsvDryRunReporter <inputCsv> <outputMarkdown>");
        }
        Path input = Path.of(args[0]).toAbsolutePath().normalize();
        Path output = Path.of(args[1]).toAbsolutePath().normalize();

        DryRunResult result = writeReport(input, output);

        System.out.printf(
                Locale.ROOT,
                "Talent CSV dry-run complete: %s%nrecords=%d, talents=%d, exPowers=%d, props=%d, issues=%d%n",
                output,
                result.csvRecords(),
                result.talentRows(),
                result.exPowerRows(),
                result.propRows(),
                result.issueCount()
        );
    }

    public static DryRunResult inspect(Path input) throws IOException {
        Report report = analyze(input);
        return DryRunResult.from(report, render(report));
    }

    public static DryRunResult writeReport(Path input, Path output) throws IOException {
        DryRunResult result = inspect(input);
        Files.createDirectories(output.getParent());
        Files.writeString(output, result.reportMarkdown(), StandardCharsets.UTF_8);
        return result;
    }

    private static Report analyze(Path input) throws IOException {
        Counter counter = new Counter();
        List<RowIssue> issues = new ArrayList<>();
        List<PropCandidate> propCandidates = new ArrayList<>();
        List<EntryCandidate> exPowerCandidates = new ArrayList<>();
        List<RelationCandidate> propRelations = new ArrayList<>();
        List<RelationCandidate> exPowerRelations = new ArrayList<>();
        Map<String, Integer> sectionCounts = new TreeMap<>();
        Map<String, Integer> timingValues = new TreeMap<>();
        Map<String, Integer> checkValues = new TreeMap<>();
        Map<String, Integer> targetValues = new TreeMap<>();
        Map<String, Integer> rangeValues = new TreeMap<>();
        Map<String, Integer> costValues = new TreeMap<>();
        Map<String, Integer> limitValues = new TreeMap<>();
        Map<String, Integer> tagValues = new TreeMap<>();

        String currentSection = null;

        CSVFormat format = CSVFormat.DEFAULT.builder()
                .setHeader(HEADERS)
                .setSkipHeaderRecord(true)
                .setIgnoreEmptyLines(false)
                .build();

        try (Reader reader = Files.newBufferedReader(input, StandardCharsets.UTF_8);
                CSVParser parser = format.parse(reader)) {
            for (CSVRecord record : parser) {
                counter.csvRecords++;
                CsvRow row = CsvRow.from(record);

                if (row.isEmpty()) {
                    counter.emptyRows++;
                    continue;
                }

                if (row.isSectionHeader()) {
                    counter.sectionRows++;
                    currentSection = row.restriction();
                    if (!SECTION_MAP.containsKey(currentSection)) {
                        issues.add(row.issue("section", "Unknown section header", currentSection));
                    }
                    continue;
                }

                if (row.name().isBlank()) {
                    issues.add(row.issue("row", "Non-empty row without a talent or prop name", row.rawSummary()));
                    continue;
                }

                RowKind rowKind = classify(row);
                if (rowKind == RowKind.PROP_MASTER) {
                    counter.propRows++;
                    increment(sectionCounts, blankLabel(nvl(currentSection)));
                    propCandidates.add(toPropCandidate(row, currentSection));
                } else {
                    counter.talentRows++;
                    increment(sectionCounts, blankLabel(nvl(currentSection)));
                    if (rowKind == RowKind.EX_POWER) {
                        counter.exPowerRows++;
                        exPowerCandidates.add(new EntryCandidate(row.recordNumber(), row.name(), currentSection));
                    }
                    analyzeTalentRow(
                            row,
                            currentSection,
                            issues,
                            timingValues,
                            checkValues,
                            targetValues,
                            rangeValues,
                            costValues,
                            limitValues,
                            tagValues
                    );
                }

                propRelations.addAll(findPropRelations(row));
                exPowerRelations.addAll(findExPowerRelations(row));
            }
        }

        Set<String> exPowerNames = exPowerCandidates.stream()
                .map(EntryCandidate::name)
                .collect(LinkedHashSet::new, LinkedHashSet::add, LinkedHashSet::addAll);
        List<RelationCandidate> filteredExPowerRelations = exPowerRelations.stream()
                .filter(relation -> exPowerNames.contains(relation.targetName()))
                .distinct()
                .toList();

        return new Report(
                input,
                Instant.now(),
                counter.csvRecords,
                counter.emptyRows,
                counter.sectionRows,
                counter.talentRows,
                counter.exPowerRows,
                counter.propRows,
                sectionCounts,
                timingValues,
                checkValues,
                targetValues,
                rangeValues,
                costValues,
                limitValues,
                tagValues,
                propCandidates,
                exPowerCandidates,
                propRelations,
                filteredExPowerRelations,
                issues
        );
    }

    private static void analyzeTalentRow(
            CsvRow row,
            String currentSection,
            List<RowIssue> issues,
            Map<String, Integer> timingValues,
            Map<String, Integer> checkValues,
            Map<String, Integer> targetValues,
            Map<String, Integer> rangeValues,
            Map<String, Integer> costValues,
            Map<String, Integer> limitValues,
            Map<String, Integer> tagValues
    ) {
        if (currentSection == null) {
            issues.add(row.issue("restriction", "Talent appears before any section header", row.name()));
        }

        String timing = row.timing();
        increment(timingValues, blankLabel(timing));
        if (!timing.isBlank() && !TIMING_MAP.containsKey(timing)) {
            issues.add(row.issue("timing", "Unmapped timing", timing));
        }
        if (timing.isBlank()) {
            issues.add(row.issue("timing", "Missing timing for talent row", row.name()));
        }

        String check = row.check();
        increment(checkValues, blankLabel(check));
        CheckParse checkParse = parseCheck(check);
        if (!check.isBlank() && !checkParse.mapped()) {
            issues.add(row.issue("check", "Unmapped check expression", check));
        }
        if (checkParse.hasUnknownStat()) {
            issues.add(row.issue("check", "Check expression contains an unknown stat", check));
        }

        String target = row.target();
        increment(targetValues, blankLabel(target));
        if (!target.isBlank() && !parseTarget(target).mapped()) {
            issues.add(row.issue("target", "Unmapped target expression", target));
        }

        String range = row.range();
        increment(rangeValues, blankLabel(range));
        if (!range.isBlank() && !parseRange(range).mapped()) {
            issues.add(row.issue("range", "Unmapped range expression", range));
        }

        String cost = row.cost();
        increment(costValues, blankLabel(cost));
        if (!cost.isBlank() && !parseCost(cost).mapped()) {
            issues.add(row.issue("cost", "Cost should remain raw/manual", cost));
        }

        String limit = row.limit();
        increment(limitValues, blankLabel(limit));
        if (!limit.isBlank() && !parseLimit(limit).mapped()) {
            issues.add(row.issue("limit", "Usage limit should remain raw/manual", limit));
        }

        Set<String> tags = row.tags();
        for (String tag : tags) {
            increment(tagValues, tag);
        }
    }

    private static RowKind classify(CsvRow row) {
        if (row.tags().contains("EX파워") || "EX 파워".equals(row.restriction())) {
            return RowKind.EX_POWER;
        }
        if (row.maxSr().isBlank()
                && row.timing().isBlank()
                && row.check().isBlank()
                && row.target().isBlank()
                && row.range().isBlank()
                && row.cost().isBlank()
                && row.limit().isBlank()
                && looksLikeProp(row.tags())) {
            return RowKind.PROP_MASTER;
        }
        return RowKind.TALENT;
    }

    private static boolean looksLikeProp(Set<String> tags) {
        return tags.stream().anyMatch(tag -> Set.of("지형", "공간", "오브젝트", "벽", "트랩").contains(tag));
    }

    private static PropCandidate toPropCandidate(CsvRow row, String section) {
        Set<String> tags = row.tags();
        String propType = null;
        if (tags.contains("지형")) {
            propType = "TERRAIN";
        } else if (tags.contains("공간")) {
            propType = "SPACE";
        } else if (tags.contains("오브젝트")) {
            propType = "OBJECT";
        } else if (tags.contains("벽")) {
            propType = "WALL";
        }

        String attribute = null;
        if (tags.contains("마법")) {
            attribute = "MAGIC";
        } else if (tags.contains("기계")) {
            attribute = "MACHINE";
        } else if (tags.contains("천연")) {
            attribute = "NATURAL";
        }

        return new PropCandidate(
                row.recordNumber(),
                row.name(),
                section,
                propType,
                attribute,
                tags.contains("트랩"),
                row.effect()
        );
    }

    private static List<RelationCandidate> findPropRelations(CsvRow row) {
        List<RelationCandidate> candidates = new ArrayList<>();
        Matcher matcher = PROP_REFERENCE.matcher(row.effect());
        while (matcher.find()) {
            candidates.add(new RelationCandidate(row.recordNumber(), row.name(), matcher.group(1), "effect"));
        }
        return candidates;
    }

    private static List<RelationCandidate> findExPowerRelations(CsvRow row) {
        if (!row.effect().contains("EX파워")) {
            return List.of();
        }
        List<RelationCandidate> candidates = new ArrayList<>();
        Matcher matcher = QUOTED_TALENT.matcher(row.effect());
        while (matcher.find()) {
            candidates.add(new RelationCandidate(row.recordNumber(), row.name(), matcher.group(1), "effect"));
        }
        return candidates;
    }

    private static CheckParse parseCheck(String value) {
        if (value.isBlank()) {
            return CheckParse.fail();
        }
        String normalized = value.replace(" ", "");
        if (Set.of("판정없음", "없음").contains(normalized)) {
            return CheckParse.ok();
        }
        if ("자동성공".equals(normalized)) {
            return CheckParse.ok();
        }
        if ("본문".equals(normalized)) {
            return CheckParse.ok();
        }
        Matcher detail = CHECK_DETAIL.matcher(value);
        if (!detail.matches()) {
            return CheckParse.fail();
        }

        StatExpression left = parseStatExpression(detail.group(2));
        StatExpression right = parseStatExpression(detail.group(3));
        return new CheckParse(true, left.unknownStat() || right.unknownStat());
    }

    private static StatExpression parseStatExpression(String expression) {
        String trimmed = clean(expression);
        if (STAT_MAP.containsKey(trimmed)) {
            return new StatExpression(false);
        }
        if (trimmed.matches("\\d+")) {
            return new StatExpression(false);
        }
        Matcher matcher = STAT_WITH_MODIFIER.matcher(trimmed);
        if (matcher.matches()) {
            return new StatExpression(!STAT_MAP.containsKey(clean(matcher.group(1))));
        }
        return new StatExpression(true);
    }

    private static ParseResult parseTarget(String value) {
        if (value.isBlank()) {
            return ParseResult.fail();
        }
        String compact = value.replace(" ", "");
        if (Set.of("자신", "단일", "본문").contains(compact)) {
            return ParseResult.ok();
        }
        if (NUMBERED_UNITS.matcher(compact).matches()
                || FORMULA_UNITS.matcher(compact).matches()
                || AREA_TARGET.matcher(compact).matches()
                || WIDE_AREA_TARGET.matcher(compact).matches()
                || LINE_TARGET.matcher(compact).matches()) {
            return ParseResult.ok();
        }
        return ParseResult.fail();
    }

    private static ParseResult parseRange(String value) {
        if (value.isBlank()) {
            return ParseResult.fail();
        }
        String compact = value.replace(" ", "");
        if (Set.of("무기", "지근", "본문").contains(compact)) {
            return ParseResult.ok();
        }
        if (NUMBERED_SQUARES.matcher(compact).matches() || FORMULA_SQUARES.matcher(compact).matches()) {
            return ParseResult.ok();
        }
        return ParseResult.fail();
    }

    private static ParseResult parseCost(String value) {
        if (value.isBlank() || "-".equals(value) || "본문".equals(value)) {
            return ParseResult.ok();
        }
        return HATE_COST.matcher(value).find() || FATE_COST.matcher(value).find()
                ? ParseResult.ok()
                : ParseResult.fail();
    }

    private static ParseResult parseLimit(String value) {
        if (value.isBlank() || "-".equals(value)) {
            return ParseResult.ok();
        }
        return USAGE_LIMIT.matcher(value).matches() ? ParseResult.ok() : ParseResult.fail();
    }

    private static String render(Report report) {
        StringBuilder out = new StringBuilder();
        out.append("# Talent CSV Dry-Run Report\n\n");
        out.append("- Generated at: `").append(report.generatedAt()).append("`\n");
        out.append("- Input: `").append(report.input()).append("`\n\n");

        out.append("## Summary\n\n");
        table(out, List.of("Metric", "Count"), List.of(
                List.of("CSV records after header", report.csvRecords()),
                List.of("Empty rows", report.emptyRows()),
                List.of("Section header rows", report.sectionRows()),
                List.of("Talent-like rows", report.talentRows()),
                List.of("EX power rows", report.exPowerRows()),
                List.of("Prop master candidate rows", report.propRows()),
                List.of("Issues / manual checks", report.issues().size()),
                List.of("Prop install relation candidates", report.propRelations().size()),
                List.of("EX power relation candidates", report.exPowerRelations().size())
        ));

        out.append("## Section Distribution\n\n");
        mapTable(out, "Section", "Rows", report.sectionCounts());

        out.append("## Source Value Distribution\n\n");
        out.append("### Timing\n\n");
        mapTable(out, "Timing", "Rows", report.timingValues());
        out.append("### Check\n\n");
        mapTable(out, "Check", "Rows", report.checkValues());
        out.append("### Target\n\n");
        mapTable(out, "Target", "Rows", report.targetValues());
        out.append("### Range\n\n");
        mapTable(out, "Range", "Rows", report.rangeValues());
        out.append("### Cost\n\n");
        mapTable(out, "Cost", "Rows", report.costValues());
        out.append("### Usage Limit\n\n");
        mapTable(out, "Usage Limit", "Rows", report.limitValues());
        out.append("### Tags\n\n");
        mapTable(out, "Tag", "Rows", report.tagValues());

        out.append("## Prop Master Candidates\n\n");
        if (report.propCandidates().isEmpty()) {
            out.append("_None._\n\n");
        } else {
            table(out, List.of("Record", "Section", "Name", "Type", "Attribute", "Trap", "Description Preview"),
                    report.propCandidates().stream()
                            .map(prop -> List.of(
                                    prop.recordNumber(),
                                    nvl(prop.section()),
                                    prop.name(),
                                    nvl(prop.propType()),
                                    nvl(prop.attribute()),
                                    prop.trap(),
                                    preview(prop.description())
                            ))
                            .toList());
        }

        out.append("## EX Power Candidates\n\n");
        table(out, List.of("Record", "Section", "Name"),
                report.exPowerCandidates().stream()
                        .map(exPower -> List.of(exPower.recordNumber(), nvl(exPower.section()), exPower.name()))
                        .toList());

        out.append("## Relation Candidates\n\n");
        out.append("### Installed Props Mentioned In Effects\n\n");
        table(out, List.of("Record", "Source Talent", "Mentioned Prop", "Column"),
                report.propRelations().stream()
                        .map(relation -> List.of(
                                relation.recordNumber(),
                                relation.sourceName(),
                                relation.targetName(),
                                relation.column()
                        ))
                        .toList());

        out.append("### EX Powers Mentioned In Effects\n\n");
        table(out, List.of("Record", "Source Talent", "Mentioned Talent", "Column"),
                report.exPowerRelations().stream()
                        .map(relation -> List.of(
                                relation.recordNumber(),
                                relation.sourceName(),
                                relation.targetName(),
                                relation.column()
                        ))
                        .toList());

        out.append("## Manual Checks\n\n");
        out.append("- Prop `destructible` is not directly present in the CSV and may need rule text review.\n");
        out.append("- Prop PR often appears in effect text as a formula, so `pr_formula` should be preferred over forced numeric PR during import.\n");
        out.append("- Acquisition restrictions inferred from section headers should be reviewed before writing to DB.\n\n");

        out.append("## Issues\n\n");
        if (report.issues().isEmpty()) {
            out.append("_No issues found._\n");
        } else {
            table(out, List.of("Record", "Name", "Column", "Issue", "Value"),
                    report.issues().stream()
                            .sorted(Comparator.comparingLong(RowIssue::recordNumber))
                            .map(issue -> List.of(
                                    issue.recordNumber(),
                                    issue.name(),
                                    issue.column(),
                                    issue.message(),
                                    preview(issue.value())
                            ))
                            .toList());
        }
        return out.toString();
    }

    private static void mapTable(StringBuilder out, String keyHeader, String valueHeader, Map<String, Integer> values) {
        table(out, List.of(keyHeader, valueHeader),
                values.entrySet().stream()
                        .map(entry -> List.of(entry.getKey(), entry.getValue()))
                        .toList());
    }

    private static void table(StringBuilder out, List<String> headers, List<? extends List<?>> rows) {
        if (rows.isEmpty()) {
            out.append("_None._\n\n");
            return;
        }
        out.append("| ");
        out.append(String.join(" | ", headers));
        out.append(" |\n| ");
        out.append(headers.stream().map(header -> "---").reduce((left, right) -> left + " | " + right).orElse("---"));
        out.append(" |\n");
        for (List<?> row : rows) {
            out.append("| ");
            out.append(row.stream()
                    .map(value -> escapeMarkdown(String.valueOf(value)))
                    .reduce((left, right) -> left + " | " + right)
                    .orElse(""));
            out.append(" |\n");
        }
        out.append("\n");
    }

    private static String escapeMarkdown(String value) {
        return value
                .replace("\r", " ")
                .replace("\n", " ")
                .replace("|", "\\|");
    }

    private static String preview(String value) {
        String cleaned = value == null ? "" : value.replace("\r", " ").replace("\n", " ").strip();
        if (cleaned.length() <= 90) {
            return cleaned;
        }
        return cleaned.substring(0, 87) + "...";
    }

    private static String nvl(String value) {
        return value == null ? "" : value;
    }

    private static String blankLabel(String value) {
        return value.isBlank() ? "(blank)" : value;
    }

    private static void increment(Map<String, Integer> counts, String key) {
        counts.merge(key, 1, Integer::sum);
    }

    private static String clean(String value) {
        if (value == null) {
            return "";
        }
        return value
                .replace('\u00A0', ' ')
                .replace("\u200B", "")
                .strip();
    }

    private static <T> Map<String, T> orderedMap(Map<String, T> values) {
        return values.entrySet().stream()
                .sorted(Map.Entry.comparingByKey())
                .collect(
                        LinkedHashMap::new,
                        (map, entry) -> map.put(entry.getKey(), entry.getValue()),
                        LinkedHashMap::putAll
                );
    }

    private enum RowKind {
        TALENT,
        EX_POWER,
        PROP_MASTER
    }

    private static final class Counter {
        private int csvRecords;
        private int emptyRows;
        private int sectionRows;
        private int talentRows;
        private int exPowerRows;
        private int propRows;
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
                    clean(record.get("name")),
                    clean(record.get("restriction")),
                    clean(record.get("maxSr")),
                    clean(record.get("timing")),
                    clean(record.get("check")),
                    clean(record.get("target")),
                    clean(record.get("range")),
                    clean(record.get("cost")),
                    clean(record.get("limit")),
                    clean(record.get("tags")),
                    clean(record.get("effect")),
                    clean(record.get("flavor"))
            );
        }

        private boolean isEmpty() {
            return Arrays.stream(new String[] {
                    name,
                    restriction,
                    maxSr,
                    timing,
                    check,
                    target,
                    range,
                    cost,
                    limit,
                    tagText,
                    effect,
                    flavor
            }).allMatch(String::isBlank);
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

        private Set<String> tags() {
            Matcher matcher = TAG.matcher(tagText);
            Set<String> tags = new LinkedHashSet<>();
            while (matcher.find()) {
                tags.add(clean(matcher.group(1)));
            }
            return tags;
        }

        private RowIssue issue(String column, String message, String value) {
            return new RowIssue(recordNumber, name, column, message, value);
        }

        private String rawSummary() {
            return String.join(" / ", List.of(restriction, maxSr, timing, check, target, range, cost, limit, tagText));
        }
    }

    private record RestrictionMapping(String type, String referenceCode) {
    }

    private record ParseResult(boolean mapped) {
        private static ParseResult ok() {
            return new ParseResult(true);
        }

        private static ParseResult fail() {
            return new ParseResult(false);
        }
    }

    private record CheckParse(boolean mapped, boolean hasUnknownStat) {
        private static CheckParse ok() {
            return new CheckParse(true, false);
        }

        private static CheckParse fail() {
            return new CheckParse(false, false);
        }
    }

    private record StatExpression(boolean unknownStat) {
    }

    private record PropCandidate(
            long recordNumber,
            String name,
            String section,
            String propType,
            String attribute,
            boolean trap,
            String description
    ) {
    }

    private record EntryCandidate(long recordNumber, String name, String section) {
    }

    private record RelationCandidate(long recordNumber, String sourceName, String targetName, String column) {
    }

    private record RowIssue(long recordNumber, String name, String column, String message, String value) {
    }

    private record Report(
            Path input,
            Instant generatedAt,
            int csvRecords,
            int emptyRows,
            int sectionRows,
            int talentRows,
            int exPowerRows,
            int propRows,
            Map<String, Integer> sectionCounts,
            Map<String, Integer> timingValues,
            Map<String, Integer> checkValues,
            Map<String, Integer> targetValues,
            Map<String, Integer> rangeValues,
            Map<String, Integer> costValues,
            Map<String, Integer> limitValues,
            Map<String, Integer> tagValues,
            List<PropCandidate> propCandidates,
            List<EntryCandidate> exPowerCandidates,
            List<RelationCandidate> propRelations,
            List<RelationCandidate> exPowerRelations,
            List<RowIssue> issues
    ) {
    }

    public record DryRunResult(
            int csvRecords,
            int emptyRows,
            int sectionRows,
            int talentRows,
            int exPowerRows,
            int propRows,
            int issueCount,
            int propRelationRows,
            int exPowerRelationRows,
            String reportMarkdown
    ) {

        private static DryRunResult from(Report report, String reportMarkdown) {
            return new DryRunResult(
                    report.csvRecords(),
                    report.emptyRows(),
                    report.sectionRows(),
                    report.talentRows(),
                    report.exPowerRows(),
                    report.propRows(),
                    report.issues().size(),
                    report.propRelations().size(),
                    report.exPowerRelations().size(),
                    reportMarkdown
            );
        }
    }
}
