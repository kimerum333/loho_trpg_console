package com.loho.trpgconsole.item.importer;

import java.io.IOException;
import java.io.StringReader;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Instant;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

import org.apache.commons.csv.CSVFormat;
import org.apache.commons.csv.CSVParser;
import org.apache.commons.csv.CSVRecord;

import com.loho.trpgconsole.item.domain.ItemCategory;
import com.loho.trpgconsole.item.domain.ItemEquipmentPosition;
import com.loho.trpgconsole.item.domain.ItemSourceRowKind;
import com.loho.trpgconsole.item.domain.ItemWeaponAttackType;
import com.loho.trpgconsole.item.domain.ItemWeaponType;

public final class ItemCsvParser {

    private static final Pattern TAG = Pattern.compile("\\[([^\\]]+)]");
    private static final Pattern BRACKETED_NAME = Pattern.compile("[\\[《]([^\\]》]+)[\\]》]");
    private static final Pattern EXCLUSIVE_REQUIREMENT = Pattern.compile("((?:〈[^〉]+〉\\s*,\\s*)*〈[^〉]+〉\\s*전용|(?:〈[^〉]+〉\\s*,\\s*)*〈[^〉]*전용[^〉]*〉)");
    private static final Pattern INTEGER = Pattern.compile("-?\\d+");
    private static final Set<String> CONSUMABLE_CATEGORIES = Set.of(
            "소모품",
            "식료",
            "물약",
            "주약",
            "주류",
            "두루마리",
            "영부",
            "보주"
    );

    private ItemCsvParser() {
    }

    public static ParsedItemCsv parse(List<CsvFile> files) {
        Accumulator accumulator = new Accumulator();
        for (CsvFile file : files) {
            parseFile(file, accumulator);
        }
        ParsedItemCsv parsed = accumulator.toParsed();
        return new ParsedItemCsv(
                parsed.generatedAt(),
                parsed.sourceFiles(),
                parsed.csvRecords(),
                parsed.emptyRows(),
                parsed.sectionRows(),
                parsed.skippedRows(),
                parsed.itemRows(),
                parsed.prefixRows(),
                parsed.relatedPowerRows(),
                parsed.shiftedRows(),
                parsed.issues(),
                parsed.items(),
                parsed.prefixEffects(),
                render(parsed)
        );
    }

    private static void parseFile(CsvFile file, Accumulator accumulator) {
        List<CSVRecord> records;
        try (CSVParser parser = CSVFormat.DEFAULT.parse(new StringReader(file.content()))) {
            records = parser.getRecords();
        } catch (IOException exception) {
            accumulator.issues.add(new RowIssue(file.filename(), 0, "", "file", "CSV 파일을 읽을 수 없습니다.", ""));
            return;
        }

        accumulator.sourceFiles.add(file.filename());
        Optional<Integer> headerIndex = findHeaderIndex(records);
        if (headerIndex.isEmpty()) {
            accumulator.issues.add(new RowIssue(file.filename(), 0, "", "header", "헤더 행을 찾을 수 없습니다.", ""));
            return;
        }

        List<String> headers = normalizeHeaders(records.get(headerIndex.get()));
        boolean prefixFile = isPrefixFile(file.filename(), headers);
        ItemCandidate lastItem = null;

        for (int index = headerIndex.get() + 1; index < records.size(); index++) {
            CSVRecord record = records.get(index);
            accumulator.csvRecords++;
            CsvRow row = CsvRow.from(file.filename(), record, headers);

            if (row.isEmpty()) {
                accumulator.emptyRows++;
                lastItem = null;
                continue;
            }
            if (row.isHeaderLike()) {
                accumulator.skippedRows++;
                lastItem = null;
                continue;
            }

            if (prefixFile) {
                parsePrefixRow(row, accumulator);
                continue;
            }

            if (row.isSectionOrNote()) {
                accumulator.sectionRows++;
                lastItem = null;
                continue;
            }

            if (isRelatedPower(row)) {
                ItemRelatedPowerCandidate power = toRelatedPower(row, lastItem == null ? 1 : lastItem.relatedPowers().size() + 1);
                accumulator.relatedPowersByName.putIfAbsent(power.name(), power);
                if (lastItem != null) {
                    lastItem.relatedPowers().add(power);
                }
                accumulator.relatedPowerRows++;
                continue;
            }

            if (isPropRow(row)) {
                accumulator.skippedRows++;
                continue;
            }

            NormalizedItemRow normalized = normalizeItemRow(row);
            if (normalized == null) {
                accumulator.skippedRows++;
                continue;
            }

            Optional<Integer> rank = parseInt(normalized.rankRaw());
            if (rank.isEmpty() || rank.get() < 0 || rank.get() > 99) {
                accumulator.issues.add(row.issue("rank", "IR은 0부터 99 사이의 정수여야 합니다.", normalized.rankRaw()));
                continue;
            }

            Optional<Integer> magicGrade = parseOptionalInt(normalized.magicGradeRaw());
            if (magicGrade.isPresent() && (magicGrade.get() < 0 || magicGrade.get() > 99)) {
                accumulator.issues.add(row.issue("magicGrade", "MG는 0부터 99 사이의 정수여야 합니다.", normalized.magicGradeRaw()));
                continue;
            }

            ItemCandidate item = toItemCandidate(
                    row,
                    normalized,
                    rank.get(),
                    magicGrade.orElse(null),
                    accumulator.items.size() + 1
            );
            accumulator.items.add(item);
            lastItem = item;
            if (item.sourceRowKind() == ItemSourceRowKind.SHIFTED_SUMMON) {
                accumulator.shiftedRows++;
            }
        }
    }

    private static void parsePrefixRow(CsvRow row, Accumulator accumulator) {
        if (row.name().isBlank()) {
            accumulator.sectionRows++;
            return;
        }
        String magicGradeRaw = row.get("magicGrade");
        if (magicGradeRaw.isBlank()) {
            accumulator.sectionRows++;
            return;
        }
        Optional<Integer> magicGrade = parseInt(magicGradeRaw);
        if (magicGrade.isEmpty() || magicGrade.get() < 0 || magicGrade.get() > 99) {
            accumulator.issues.add(row.issue("magicGrade", "프리픽스드 MG는 0부터 99 사이의 정수여야 합니다.", magicGradeRaw));
            return;
        }

        String applicableRaw = row.get("applicableRaw");
        if (applicableRaw.isBlank()) {
            accumulator.issues.add(row.issue("applicableRaw", "프리픽스드 대응 태그가 비어 있습니다.", row.name()));
            return;
        }

        List<PrefixCandidate> prefixes = toPrefixCandidates(row, magicGrade.get(), applicableRaw, accumulator.prefixEffects.size() + 1);
        accumulator.prefixEffects.addAll(prefixes);
        accumulator.prefixRows += prefixes.size();
    }

    private static List<PrefixCandidate> toPrefixCandidates(CsvRow row, int magicGrade, String applicableRaw, int firstDisplayOrder) {
        String effect = row.get("effect");
        String exclusiveRequirementRaw = inferExclusiveRequirementRaw(applicableRaw, effect);
        String applicableItemNames = inferApplicableItemNames(applicableRaw);
        boolean uniquePossessionLimit = inferUniquePossessionLimit(effect);
        boolean repeatable = inferRepeatable(effect);

        SelectableVariants variants = selectableVariants(effect);
        boolean useExplicitNames = variants.names().size() == variants.options().size();
        List<PrefixCandidate> candidates = new ArrayList<>();
        if (variants.options().isEmpty() || useExplicitNames) {
            candidates.add(toPrefixCandidate(
                    row,
                    row.name(),
                    magicGrade,
                    repeatable,
                    applicableRaw,
                    exclusiveRequirementRaw,
                    applicableItemNames,
                    uniquePossessionLimit,
                    effect,
                    firstDisplayOrder
            ));
        } else {
            String defaultOption = defaultSelectableOption(effect).orElse("기본");
            candidates.add(toPrefixCandidate(
                    row,
                    row.name() + "(" + defaultOption + ")",
                    magicGrade,
                    repeatable,
                    applicableRaw,
                    exclusiveRequirementRaw,
                    applicableItemNames,
                    uniquePossessionLimit,
                    selectedVariantEffect(effect, defaultOption),
                    firstDisplayOrder
            ));
        }

        for (int index = 0; index < variants.options().size(); index++) {
            String option = variants.options().get(index);
            String name = useExplicitNames ? variants.names().get(index) : row.name() + "(" + option + ")";
            candidates.add(toPrefixCandidate(
                    row,
                    name,
                    magicGrade,
                    repeatable,
                    applicableRaw,
                    exclusiveRequirementRaw,
                    applicableItemNames,
                    uniquePossessionLimit,
                    selectedVariantEffect(effect, option),
                    firstDisplayOrder + candidates.size()
            ));
        }
        return candidates;
    }

    private static PrefixCandidate toPrefixCandidate(
            CsvRow row,
            String name,
            int magicGrade,
            boolean repeatable,
            String applicableRaw,
            String exclusiveRequirementRaw,
            String applicableItemNames,
            boolean uniquePossessionLimit,
            String effect,
            int displayOrder
    ) {
        return new PrefixCandidate(
                codeFor("PREFIX", name),
                name,
                magicGrade,
                repeatable,
                applicableRaw,
                exclusiveRequirementRaw,
                applicableItemNames,
                uniquePossessionLimit,
                effect,
                row.filename(),
                Math.toIntExact(row.recordNumber()),
                displayOrder,
                true
        );
    }

    private static ItemCandidate toItemCandidate(
            CsvRow row,
            NormalizedItemRow normalized,
            int rank,
            Integer magicGrade,
            int displayOrder
    ) {
        Set<String> tags = tags(normalized.tagText());
        ItemWeaponType weaponType = resolveWeaponType(tags);
        ItemWeaponAttackType weaponAttackType = resolveWeaponAttackType(weaponType);
        ItemEquipmentPosition equipmentPosition = resolveEquipmentPosition(tags);
        ItemCategory category = resolveCategory(normalized.categoryRaw(), tags, weaponType);
        Integer sourceAttackPower = parseOptionalInt(normalized.attackPowerRaw()).orElse(null);
        Integer sourceMagicPower = parseOptionalInt(normalized.magicPowerRaw()).orElse(null);

        Integer attackPower = null;
        Integer extraAttackPower = null;
        if (sourceAttackPower != null) {
            if (weaponType != null) {
                attackPower = sourceAttackPower;
            } else if (tags.contains("보조장비") && tags.contains("팔")) {
                extraAttackPower = sourceAttackPower;
            }
        }

        Integer magicPower = null;
        Integer extraMagicPower = null;
        if (sourceMagicPower != null) {
            if (tags.contains("보조장비") && tags.contains("팔")) {
                extraMagicPower = sourceMagicPower;
            } else {
                magicPower = sourceMagicPower;
            }
        }

        String priceRaw = rawOrNull(normalized.priceRaw());
        Integer price = parseOptionalInt(priceRaw).orElse(null);

        return new ItemCandidate(
                codeFor("ITEM", row.name()),
                row.name(),
                category,
                rawOrNull(normalized.categoryRaw()),
                rank,
                magicGrade,
                rawOrNull(normalized.timingRaw()),
                rawOrNull(normalized.targetRaw()),
                rawOrNull(normalized.rangeRaw()),
                rawOrNull(normalized.checkRaw()),
                rawOrNull(normalized.costRaw()),
                price,
                priceRaw,
                normalized.effect(),
                rawOrNull(normalized.flavorText()),
                rawOrNull(normalized.eventName()),
                equipmentPosition,
                weaponType,
                weaponAttackType,
                tags.contains("경량"),
                tags.contains("방패"),
                tags.contains("악기"),
                tags.contains("비매품"),
                tags.contains("거래불가"),
                attackPower,
                extraAttackPower,
                parseOptionalInt(normalized.hitModifierRaw()).orElse(null),
                parseOptionalInt(normalized.physicalDefenseRaw()).orElse(null),
                parseOptionalInt(normalized.magicalDefenseRaw()).orElse(null),
                magicPower,
                extraMagicPower,
                parseOptionalInt(normalized.actionModifierRaw()).orElse(null),
                row.filename(),
                Math.toIntExact(row.recordNumber()),
                normalized.sourceRowKind(),
                displayOrder,
                true,
                new ArrayList<>(tags),
                new ArrayList<>()
        );
    }

    private static ItemRelatedPowerCandidate toRelatedPower(CsvRow row, int displayOrder) {
        if (isShiftedRelatedPower(row)) {
            return new ItemRelatedPowerCandidate(
                    row.name(),
                    rawOrNull(row.valueAt(4)),
                    rawOrNull(row.valueAt(5)),
                    rawOrNull(row.valueAt(6)),
                    rawOrNull(row.valueAt(7)),
                    rawOrNull(row.valueAt(8)),
                    rawOrNull(row.valueAt(3)),
                    row.valueAt(10),
                    displayOrder
            );
        }
        return new ItemRelatedPowerCandidate(
                row.name(),
                rawOrNull(row.get("timing")),
                rawOrNull(row.get("target")),
                rawOrNull(row.get("range")),
                rawOrNull(row.get("check")),
                rawOrNull(row.get("cost")),
                rawOrNull(row.get("tags")),
                row.get("effect"),
                displayOrder
        );
    }

    private static NormalizedItemRow normalizeItemRow(CsvRow row) {
        if (isShiftedSummon(row)) {
            return new NormalizedItemRow(
                    "소환",
                    row.valueAt(1),
                    row.valueAt(2),
                    row.valueAt(3),
                    null,
                    null,
                    row.valueAt(6),
                    null,
                    null,
                    null,
                    null,
                    null,
                    row.valueAt(4),
                    row.valueAt(5),
                    row.valueAt(7),
                    row.valueAt(8),
                    row.valueAt(9),
                    row.valueAt(10),
                    row.get("flavorText"),
                    row.get("eventName"),
                    ItemSourceRowKind.SHIFTED_SUMMON
            );
        }

        String categoryRaw = row.get("category");
        if (categoryRaw.isBlank()) {
            return null;
        }
        return new NormalizedItemRow(
                categoryRaw,
                row.get("rank"),
                row.get("magicGrade"),
                row.get("tags"),
                row.get("attackPower"),
                row.get("hitModifier"),
                row.get("range"),
                row.get("physicalDefense"),
                row.get("magicalDefense"),
                row.get("magicPower"),
                row.get("actionModifier"),
                row.get("position"),
                row.get("timing"),
                row.get("target"),
                row.get("check"),
                row.get("cost"),
                row.get("price"),
                row.get("effect"),
                row.get("flavorText"),
                row.get("eventName"),
                ItemSourceRowKind.STANDARD
        );
    }

    private static boolean isRelatedPower(CsvRow row) {
        String compactCategory = compact(row.get("category"));
        return "EX파워".equals(compactCategory)
                || "EX파워".equals(compact(row.name()))
                || row.tags().contains("EX파워")
                || isShiftedRelatedPower(row);
    }

    private static boolean isPropRow(CsvRow row) {
        return "프롭".equals(compact(row.get("category")));
    }

    private static boolean isShiftedSummon(CsvRow row) {
        return parseInt(row.get("category")).isPresent()
                && parseInt(row.get("rank")).isPresent()
                && tags(row.get("tags")).contains("소환");
    }

    private static boolean isShiftedRelatedPower(CsvRow row) {
        return row.tags().contains("EX파워")
                && row.get("timing").isBlank()
                && !row.valueAt(4).isBlank()
                && !row.valueAt(10).isBlank();
    }

    private static ItemCategory resolveCategory(String raw, Set<String> tags, ItemWeaponType weaponType) {
        String compact = compact(raw);
        if (tags.contains("소환") || compact.contains("소환")) {
            return ItemCategory.SUMMON;
        }
        if (compact.contains("마법도구") || tags.contains("마법도구")) {
            return ItemCategory.MAGIC_TOOL;
        }
        if (compact.contains("방어구")) {
            return ItemCategory.ARMOR;
        }
        if (compact.contains("보조장비") || compact.contains("방패") || tags.contains("보조장비") || tags.contains("방패")) {
            return ItemCategory.SUPPORT;
        }
        if (compact.contains("수납아이템")) {
            return ItemCategory.STORAGE;
        }
        if (compact.contains("서비스")) {
            return ItemCategory.SERVICE;
        }
        if (CONSUMABLE_CATEGORIES.contains(raw) || CONSUMABLE_CATEGORIES.contains(compact)) {
            return ItemCategory.CONSUMABLE;
        }
        if (compact.contains("무기") && weaponType != null) {
            return ItemCategory.WEAPON;
        }
        return ItemCategory.OTHER;
    }

    private static ItemEquipmentPosition resolveEquipmentPosition(Set<String> tags) {
        if (tags.contains("한손")) {
            return ItemEquipmentPosition.ONE_HAND;
        }
        if (tags.contains("양손")) {
            return ItemEquipmentPosition.TWO_HANDS;
        }
        if (tags.contains("머리")) {
            return ItemEquipmentPosition.HEAD;
        }
        if (tags.contains("다리")) {
            return ItemEquipmentPosition.LEGS;
        }
        if (tags.contains("팔")) {
            return ItemEquipmentPosition.ARMS;
        }
        if (tags.contains("연갑")) {
            return ItemEquipmentPosition.LIGHT_ARMOR;
        }
        if (tags.contains("경갑") || tags.contains("평갑")) {
            return ItemEquipmentPosition.MEDIUM_ARMOR;
        }
        if (tags.contains("중갑")) {
            return ItemEquipmentPosition.HEAVY_ARMOR;
        }
        if (tags.contains("외투")) {
            return ItemEquipmentPosition.CLOAK;
        }
        if (tags.contains("가방")) {
            return ItemEquipmentPosition.BAG;
        }
        if (tags.contains("보조장비")) {
            return ItemEquipmentPosition.SUPPORT;
        }
        return null;
    }

    private static ItemWeaponType resolveWeaponType(Set<String> tags) {
        if (tags.contains("검")) {
            return ItemWeaponType.SWORD;
        }
        if (tags.contains("둔기/도끼")) {
            return ItemWeaponType.MACE_AXE;
        }
        if (tags.contains("지팡이")) {
            return ItemWeaponType.STAFF;
        }
        if (tags.contains("카타나")) {
            return ItemWeaponType.KATANA;
        }
        if (tags.contains("채찍")) {
            return ItemWeaponType.WHIP;
        }
        if (tags.contains("창")) {
            return ItemWeaponType.SPEAR;
        }
        if (tags.contains("쇠뇌")) {
            return ItemWeaponType.CROSSBOW;
        }
        if (tags.contains("투척")) {
            return ItemWeaponType.THROWN;
        }
        if (tags.contains("활")) {
            return ItemWeaponType.BOW;
        }
        if (tags.contains("격투")) {
            return ItemWeaponType.MARTIAL;
        }
        return null;
    }

    private static ItemWeaponAttackType resolveWeaponAttackType(ItemWeaponType weaponType) {
        if (weaponType == null) {
            return null;
        }
        return switch (weaponType) {
            case THROWN, BOW, CROSSBOW -> ItemWeaponAttackType.RANGED;
            default -> ItemWeaponAttackType.MELEE;
        };
    }

    private static Optional<Integer> parseOptionalInt(String value) {
        if (value == null || value.isBlank() || "-".equals(value)) {
            return Optional.empty();
        }
        return parseInt(value);
    }

    private static Optional<Integer> parseInt(String value) {
        String cleaned = clean(value);
        if (!INTEGER.matcher(cleaned).matches()) {
            return Optional.empty();
        }
        return Optional.of(Integer.parseInt(cleaned));
    }

    private static boolean inferRepeatable(String effect) {
        String cleaned = clean(effect);
        return cleaned.contains("중복해 선택 가능")
                || cleaned.contains("중복 선택 가능")
                || cleaned.contains("몇 번이고 부여")
                || cleaned.contains("몇 번이든 부여")
                || (cleaned.contains("다른 프리픽스드") && cleaned.contains("추가로 부여할 수"));
    }

    private static String inferExclusiveRequirementRaw(String applicableRaw, String effect) {
        return findExclusiveRequirement(applicableRaw)
                .or(() -> findExclusiveRequirement(effect))
                .orElse(null);
    }

    private static Optional<String> findExclusiveRequirement(String text) {
        Matcher matcher = EXCLUSIVE_REQUIREMENT.matcher(clean(text));
        if (!matcher.find()) {
            return Optional.empty();
        }
        return Optional.of(clean(matcher.group(1)));
    }

    private static String inferApplicableItemNames(String applicableRaw) {
        String cleaned = clean(applicableRaw);
        if (cleaned.isBlank() || cleaned.contains("[") || cleaned.contains("〈") || "모든무기".equals(compact(cleaned))) {
            return null;
        }
        List<String> names = Arrays.stream(cleaned.split(","))
                .map(ItemCsvParser::clean)
                .filter(name -> !name.isBlank())
                .toList();
        return names.isEmpty() ? null : String.join(", ", names);
    }

    private static boolean inferUniquePossessionLimit(String effect) {
        return clean(effect).contains("2개 이상 소지할 수 없다");
    }

    private static SelectableVariants selectableVariants(String effect) {
        String cleaned = clean(effect);
        int start = cleaned.indexOf("이 효과를 선택할 때");
        if (start < 0) {
            return SelectableVariants.empty();
        }
        int end = cleaned.indexOf("중 하나로 바꾸어도 좋다", start);
        if (end < 0) {
            return SelectableVariants.empty();
        }

        List<String> options = bracketValues(cleaned.substring(start, end));
        if (options.isEmpty()) {
            return SelectableVariants.empty();
        }

        int nameStart = cleaned.indexOf("접두어를", end);
        if (nameStart < 0) {
            return new SelectableVariants(options, List.of());
        }
        int nameEnd = cleaned.indexOf("변경할 것", nameStart);
        String nameSegment = nameEnd < 0 ? cleaned.substring(nameStart) : cleaned.substring(nameStart, nameEnd);
        return new SelectableVariants(options, bracketValues(nameSegment));
    }

    private static Optional<String> defaultSelectableOption(String effect) {
        String cleaned = clean(effect);
        int start = cleaned.indexOf("이 효과를 선택할 때");
        if (start < 0) {
            return Optional.empty();
        }
        List<String> values = bracketValues(cleaned.substring(0, start));
        if (values.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(values.get(values.size() - 1));
    }

    private static List<String> bracketValues(String text) {
        Matcher matcher = TAG.matcher(clean(text));
        List<String> values = new ArrayList<>();
        while (matcher.find()) {
            values.add(clean(matcher.group(1)));
        }
        return values;
    }

    private static String selectedVariantEffect(String effect, String option) {
        return "선택값: [" + option + "]\n원문 효과: " + clean(effect);
    }

    private static Optional<Integer> findHeaderIndex(List<CSVRecord> records) {
        for (int index = 0; index < records.size(); index++) {
            List<String> values = recordValues(records.get(index));
            if (values.stream().anyMatch(value -> Set.of("이름", "분류", "접두어", "아이템 효과").contains(clean(value)))) {
                return Optional.of(index);
            }
        }
        return Optional.empty();
    }

    private static List<String> normalizeHeaders(CSVRecord headerRecord) {
        List<String> headers = new ArrayList<>();
        List<String> values = recordValues(headerRecord);
        boolean hasExplicitNameHeader = values.stream()
                .map(ItemCsvParser::compact)
                .anyMatch(value -> Set.of("이름", "접두어").contains(value));
        for (int index = 0; index < values.size(); index++) {
            headers.add(normalizeHeader(values.get(index), index, hasExplicitNameHeader));
        }
        return headers;
    }

    private static String normalizeHeader(String value, int index, boolean hasExplicitNameHeader) {
        String compact = compact(value);
        if (compact.isBlank()) {
            return index == 0 && !hasExplicitNameHeader ? "name" : "skip" + index;
        }
        return switch (compact) {
            case "이름", "접두어" -> "name";
            case "분류" -> "category";
            case "랭크" -> "rank";
            case "MG" -> "magicGrade";
            case "태그" -> "tags";
            case "부위" -> "position";
            case "공격력" -> "attackPower";
            case "명중치", "명중" -> "hitModifier";
            case "사거리" -> "range";
            case "물리방어" -> "physicalDefense";
            case "마법방어" -> "magicalDefense";
            case "마력" -> "magicPower";
            case "행동력", "행동" -> "actionModifier";
            case "타이밍" -> "timing";
            case "대상" -> "target";
            case "판정" -> "check";
            case "코스트" -> "cost";
            case "가격" -> "price";
            case "효과", "아이템효과" -> "effect";
            case "플레이버텍스트" -> "flavorText";
            case "추가된이벤트" -> "eventName";
            case "대응태그" -> "applicableRaw";
            default -> compact.startsWith("MG") ? "skip" + index : "skip" + index;
        };
    }

    private static boolean isPrefixFile(String filename, List<String> headers) {
        return filename.contains("프리픽스드")
                || (headers.contains("magicGrade") && headers.contains("applicableRaw"));
    }

    private static Set<String> tags(String tagText) {
        Matcher matcher = TAG.matcher(clean(tagText));
        Set<String> tags = new LinkedHashSet<>();
        while (matcher.find()) {
            tags.add(clean(matcher.group(1)));
        }
        return tags;
    }

    private static String render(ParsedItemCsv parsed) {
        StringBuilder out = new StringBuilder();
        out.append("# Item CSV Dry-Run Report\n\n");
        out.append("- Generated at: `").append(parsed.generatedAt()).append("`\n");
        out.append("- Source files: `").append(parsed.sourceFiles().size()).append("`\n\n");
        table(out, List.of("Metric", "Count"), List.of(
                List.of("CSV records after headers", parsed.csvRecords()),
                List.of("Empty rows", parsed.emptyRows()),
                List.of("Section/note rows", parsed.sectionRows()),
                List.of("Skipped rows", parsed.skippedRows()),
                List.of("Item rows", parsed.itemRows()),
                List.of("Prefix effect rows", parsed.prefixRows()),
                List.of("Related EX power rows", parsed.relatedPowerRows()),
                List.of("Shifted summon rows normalized", parsed.shiftedRows()),
                List.of("Issues", parsed.issues().size())
        ));

        Map<String, Integer> categoryCounts = new TreeMap<>();
        Map<String, Integer> weaponCounts = new TreeMap<>();
        Map<String, Integer> tagCounts = new TreeMap<>();
        for (ItemCandidate item : parsed.items()) {
            increment(categoryCounts, item.category().getDisplayName());
            if (item.weaponType() != null) {
                increment(weaponCounts, item.weaponType().getDisplayName());
            }
            for (String tag : item.tags()) {
                increment(tagCounts, tag);
            }
        }

        out.append("## Item Categories\n\n");
        mapTable(out, "Category", "Rows", categoryCounts);
        out.append("## Weapon Types\n\n");
        mapTable(out, "Weapon", "Rows", weaponCounts);
        out.append("## Tags\n\n");
        mapTable(out, "Tag", "Rows", tagCounts);

        out.append("## Issues\n\n");
        if (parsed.issues().isEmpty()) {
            out.append("_No issues found._\n");
        } else {
            table(out, List.of("File", "Record", "Name", "Column", "Issue", "Value"),
                    parsed.issues().stream()
                            .map(issue -> List.of(
                                    issue.filename(),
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

    private static void increment(Map<String, Integer> counts, String key) {
        counts.merge(key, 1, Integer::sum);
    }

    private static void linkMentionedPowers(List<ItemCandidate> items, Map<String, ItemRelatedPowerCandidate> powersByName) {
        if (powersByName.isEmpty()) {
            return;
        }
        for (ItemCandidate item : items) {
            if (!item.effect().contains("EX파워")) {
                continue;
            }
            Set<String> currentNames = item.relatedPowers().stream()
                    .map(ItemRelatedPowerCandidate::name)
                    .collect(LinkedHashSet::new, LinkedHashSet::add, LinkedHashSet::addAll);
            for (String name : findMentionedPowerNames(item.effect())) {
                ItemRelatedPowerCandidate power = powersByName.get(name);
                if (power != null && currentNames.add(power.name())) {
                    item.relatedPowers().add(new ItemRelatedPowerCandidate(
                            power.name(),
                            power.timingRaw(),
                            power.targetRaw(),
                            power.rangeRaw(),
                            power.checkRaw(),
                            power.costRaw(),
                            power.tagsRaw(),
                            power.effect(),
                            item.relatedPowers().size() + 1
                    ));
                }
            }
        }
    }

    private static List<String> findMentionedPowerNames(String effect) {
        Set<String> names = new LinkedHashSet<>();
        Matcher matcher = BRACKETED_NAME.matcher(effect);
        while (matcher.find()) {
            names.add(clean(matcher.group(1)));
        }
        return new ArrayList<>(names);
    }

    private static List<String> recordValues(CSVRecord record) {
        List<String> values = new ArrayList<>();
        for (String value : record) {
            values.add(clean(value));
        }
        return values;
    }

    private static String compact(String value) {
        return clean(value).replace(" ", "");
    }

    private static String rawOrNull(String value) {
        String cleaned = clean(value);
        return cleaned.isBlank() ? null : cleaned;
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

    private static String codeFor(String prefix, String name) {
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

    public record CsvFile(String filename, String content) {
    }

    public record ParsedItemCsv(
            Instant generatedAt,
            List<String> sourceFiles,
            int csvRecords,
            int emptyRows,
            int sectionRows,
            int skippedRows,
            int itemRows,
            int prefixRows,
            int relatedPowerRows,
            int shiftedRows,
            List<RowIssue> issues,
            List<ItemCandidate> items,
            List<PrefixCandidate> prefixEffects,
            String reportMarkdown
    ) {
    }

    public record RowIssue(
            String filename,
            long recordNumber,
            String name,
            String column,
            String message,
            String value
    ) {
    }

    public record ItemCandidate(
            String code,
            String name,
            ItemCategory category,
            String categoryRaw,
            int rank,
            Integer magicGrade,
            String timingRaw,
            String targetRaw,
            String rangeRaw,
            String checkRaw,
            String costRaw,
            Integer price,
            String priceRaw,
            String effect,
            String flavorText,
            String eventName,
            ItemEquipmentPosition equipmentPosition,
            ItemWeaponType weaponType,
            ItemWeaponAttackType weaponAttackType,
            boolean lightweight,
            boolean shield,
            boolean instrument,
            boolean notForSale,
            boolean tradeLocked,
            Integer attackPower,
            Integer extraAttackPower,
            Integer hitModifier,
            Integer physicalDefense,
            Integer magicalDefense,
            Integer magicPower,
            Integer extraMagicPower,
            Integer actionModifier,
            String sourceFile,
            int sourceRecordNumber,
            ItemSourceRowKind sourceRowKind,
            int displayOrder,
            boolean active,
            List<String> tags,
            List<ItemRelatedPowerCandidate> relatedPowers
    ) {
    }

    public record ItemRelatedPowerCandidate(
            String name,
            String timingRaw,
            String targetRaw,
            String rangeRaw,
            String checkRaw,
            String costRaw,
            String tagsRaw,
            String effect,
            int displayOrder
    ) {
    }

    public record PrefixCandidate(
            String code,
            String name,
            int magicGrade,
            boolean repeatable,
            String applicableRaw,
            String exclusiveRequirementRaw,
            String applicableItemNames,
            boolean uniquePossessionLimit,
            String effect,
            String sourceFile,
            int sourceRecordNumber,
            int displayOrder,
            boolean active
    ) {
    }

    private record NormalizedItemRow(
            String categoryRaw,
            String rankRaw,
            String magicGradeRaw,
            String tagText,
            String attackPowerRaw,
            String hitModifierRaw,
            String rangeRaw,
            String physicalDefenseRaw,
            String magicalDefenseRaw,
            String magicPowerRaw,
            String actionModifierRaw,
            String positionRaw,
            String timingRaw,
            String targetRaw,
            String checkRaw,
            String costRaw,
            String priceRaw,
            String effect,
            String flavorText,
            String eventName,
            ItemSourceRowKind sourceRowKind
    ) {
    }

    private record SelectableVariants(
            List<String> options,
            List<String> names
    ) {

        private static SelectableVariants empty() {
            return new SelectableVariants(List.of(), List.of());
        }
    }

    private static final class Accumulator {
        private final List<String> sourceFiles = new ArrayList<>();
        private final List<RowIssue> issues = new ArrayList<>();
        private final List<ItemCandidate> items = new ArrayList<>();
        private final List<PrefixCandidate> prefixEffects = new ArrayList<>();
        private final Map<String, ItemRelatedPowerCandidate> relatedPowersByName = new LinkedHashMap<>();
        private int csvRecords;
        private int emptyRows;
        private int sectionRows;
        private int skippedRows;
        private int prefixRows;
        private int relatedPowerRows;
        private int shiftedRows;

        private ParsedItemCsv toParsed() {
            linkMentionedPowers(items, relatedPowersByName);
            return new ParsedItemCsv(
                    Instant.now(),
                    List.copyOf(sourceFiles),
                    csvRecords,
                    emptyRows,
                    sectionRows,
                    skippedRows,
                    items.size(),
                    prefixRows,
                    relatedPowerRows,
                    shiftedRows,
                    List.copyOf(issues),
                    List.copyOf(items),
                    List.copyOf(prefixEffects),
                    ""
            );
        }
    }

    private record CsvRow(
            String filename,
            long recordNumber,
            List<String> values,
            Map<String, String> valuesByKey
    ) {

        private static CsvRow from(String filename, CSVRecord record, List<String> headers) {
            List<String> values = recordValues(record);
            Map<String, String> valuesByKey = new LinkedHashMap<>();
            for (int index = 0; index < headers.size(); index++) {
                String key = headers.get(index);
                if (key.startsWith("skip")) {
                    continue;
                }
                String value = index < values.size() ? values.get(index) : "";
                valuesByKey.putIfAbsent(key, value);
            }
            return new CsvRow(filename, record.getRecordNumber(), values, valuesByKey);
        }

        private String name() {
            return get("name");
        }

        private String get(String key) {
            return valuesByKey.getOrDefault(key, "");
        }

        private String valueAt(int index) {
            return index < values.size() ? values.get(index) : "";
        }

        private Set<String> tags() {
            return ItemCsvParser.tags(get("tags"));
        }

        private boolean isEmpty() {
            return values.stream().allMatch(String::isBlank);
        }

        private boolean isHeaderLike() {
            return Set.of("이름", "접두어").contains(name())
                    || "분류".equals(get("category"))
                    || "랭크".equals(get("rank"))
                    || ("소환 아이템".equals(name()) && "랭크".equals(get("category")) && "MG".equals(get("rank")));
        }

        private boolean isSectionOrNote() {
            if (name().isBlank() && !get("category").isBlank()) {
                return true;
            }
            if (!name().isBlank() && get("rank").isBlank() && get("tags").isBlank()) {
                return true;
            }
            return name().isBlank();
        }

        private RowIssue issue(String column, String message, String value) {
            return new RowIssue(filename, recordNumber, name(), column, message, value);
        }
    }
}
