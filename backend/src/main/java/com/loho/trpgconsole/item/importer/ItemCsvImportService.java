package com.loho.trpgconsole.item.importer;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import com.loho.trpgconsole.common.exception.BusinessRuleViolationException;
import com.loho.trpgconsole.item.domain.Item;
import com.loho.trpgconsole.item.domain.ItemRelatedPower;
import com.loho.trpgconsole.item.domain.ItemRepository;
import com.loho.trpgconsole.item.domain.PrefixEffect;
import com.loho.trpgconsole.item.domain.PrefixEffectRepository;
import com.loho.trpgconsole.item.importer.ItemCsvParser.CsvFile;
import com.loho.trpgconsole.item.importer.ItemCsvParser.ItemCandidate;
import com.loho.trpgconsole.item.importer.ItemCsvParser.ItemRelatedPowerCandidate;
import com.loho.trpgconsole.item.importer.ItemCsvParser.ParsedItemCsv;
import com.loho.trpgconsole.item.importer.ItemCsvParser.PrefixCandidate;
import com.loho.trpgconsole.item.presentation.ItemImportPreviewResponse;
import com.loho.trpgconsole.item.presentation.ItemImportResultResponse;

@Service
public class ItemCsvImportService {

    private final ItemRepository itemRepository;
    private final PrefixEffectRepository prefixEffectRepository;

    public ItemCsvImportService(ItemRepository itemRepository, PrefixEffectRepository prefixEffectRepository) {
        this.itemRepository = itemRepository;
        this.prefixEffectRepository = prefixEffectRepository;
    }

    public ItemImportPreviewResponse dryRun(List<MultipartFile> files) {
        return ItemImportPreviewResponse.from(parseFiles(files));
    }

    @Transactional
    public ItemImportResultResponse importCsvs(List<MultipartFile> files) {
        ParsedItemCsv parsed = parseFiles(files);
        if (!parsed.issues().isEmpty()) {
            throw new BusinessRuleViolationException("dry-run issues must be resolved before import");
        }

        int createdPrefixEffects = 0;
        int updatedPrefixEffects = 0;
        for (PrefixCandidate candidate : parsed.prefixEffects()) {
            if (upsertPrefixEffect(candidate)) {
                createdPrefixEffects++;
            } else {
                updatedPrefixEffects++;
            }
        }
        deactivateMissingPrefixEffects(parsed);

        int createdItems = 0;
        int updatedItems = 0;
        for (ItemCandidate candidate : parsed.items()) {
            if (upsertItem(candidate)) {
                createdItems++;
            } else {
                updatedItems++;
            }
        }

        return ItemImportResultResponse.from(
                parsed,
                createdItems,
                updatedItems,
                createdPrefixEffects,
                updatedPrefixEffects
        );
    }

    private boolean upsertItem(ItemCandidate candidate) {
        Optional<Item> existing = itemRepository.findByCode(candidate.code());
        Item item;
        boolean created;
        if (existing.isPresent()) {
            item = existing.get();
            item.update(
                    candidate.code(),
                    candidate.name(),
                    candidate.category(),
                    candidate.categoryRaw(),
                    candidate.rank(),
                    candidate.magicGrade(),
                    candidate.timingRaw(),
                    candidate.targetRaw(),
                    candidate.rangeRaw(),
                    candidate.checkRaw(),
                    candidate.costRaw(),
                    candidate.price(),
                    candidate.priceRaw(),
                    candidate.effect(),
                    candidate.flavorText(),
                    candidate.eventName(),
                    candidate.equipmentPosition(),
                    candidate.weaponType(),
                    candidate.weaponAttackType(),
                    candidate.lightweight(),
                    candidate.shield(),
                    candidate.instrument(),
                    candidate.notForSale(),
                    candidate.tradeLocked(),
                    candidate.attackPower(),
                    candidate.extraAttackPower(),
                    candidate.hitModifier(),
                    candidate.physicalDefense(),
                    candidate.magicalDefense(),
                    candidate.magicPower(),
                    candidate.extraMagicPower(),
                    candidate.actionModifier(),
                    candidate.sourceFile(),
                    candidate.sourceRecordNumber(),
                    candidate.sourceRowKind(),
                    candidate.displayOrder(),
                    candidate.active()
            );
            created = false;
        } else {
            item = Item.create(
                    candidate.code(),
                    candidate.name(),
                    candidate.category(),
                    candidate.categoryRaw(),
                    candidate.rank(),
                    candidate.magicGrade(),
                    candidate.timingRaw(),
                    candidate.targetRaw(),
                    candidate.rangeRaw(),
                    candidate.checkRaw(),
                    candidate.costRaw(),
                    candidate.price(),
                    candidate.priceRaw(),
                    candidate.effect(),
                    candidate.flavorText(),
                    candidate.eventName(),
                    candidate.equipmentPosition(),
                    candidate.weaponType(),
                    candidate.weaponAttackType(),
                    candidate.lightweight(),
                    candidate.shield(),
                    candidate.instrument(),
                    candidate.notForSale(),
                    candidate.tradeLocked(),
                    candidate.attackPower(),
                    candidate.extraAttackPower(),
                    candidate.hitModifier(),
                    candidate.physicalDefense(),
                    candidate.magicalDefense(),
                    candidate.magicPower(),
                    candidate.extraMagicPower(),
                    candidate.actionModifier(),
                    candidate.sourceFile(),
                    candidate.sourceRecordNumber(),
                    candidate.sourceRowKind(),
                    candidate.displayOrder(),
                    candidate.active()
            );
            created = true;
        }

        item.replaceTags(candidate.tags());
        item.replaceRelatedPowers(candidate.relatedPowers().stream()
                .map(power -> toRelatedPower(item, power))
                .toList());
        itemRepository.save(item);
        return created;
    }

    private void deactivateMissingPrefixEffects(ParsedItemCsv parsed) {
        if (parsed.prefixEffects().isEmpty()) {
            return;
        }
        Set<String> importedCodes = parsed.prefixEffects().stream()
                .map(PrefixCandidate::code)
                .collect(Collectors.toSet());
        prefixEffectRepository.findBySourceFileInAndActiveTrue(parsed.sourceFiles()).stream()
                .filter(prefixEffect -> !importedCodes.contains(prefixEffect.getCode()))
                .forEach(PrefixEffect::deactivate);
    }

    private ItemRelatedPower toRelatedPower(Item item, ItemRelatedPowerCandidate candidate) {
        return new ItemRelatedPower(
                item,
                candidate.name(),
                candidate.timingRaw(),
                candidate.targetRaw(),
                candidate.rangeRaw(),
                candidate.checkRaw(),
                candidate.costRaw(),
                candidate.tagsRaw(),
                candidate.effect(),
                candidate.displayOrder()
        );
    }

    private boolean upsertPrefixEffect(PrefixCandidate candidate) {
        Optional<PrefixEffect> existing = prefixEffectRepository.findByCode(candidate.code());
        if (existing.isPresent()) {
            existing.get().update(
                    candidate.code(),
                    candidate.name(),
                    candidate.magicGrade(),
                    candidate.repeatable(),
                    candidate.applicableRaw(),
                    candidate.exclusiveRequirementRaw(),
                    candidate.applicableItemNames(),
                    candidate.uniquePossessionLimit(),
                    candidate.effect(),
                    candidate.sourceFile(),
                    candidate.sourceRecordNumber(),
                    candidate.displayOrder(),
                    candidate.active()
            );
            return false;
        }

        prefixEffectRepository.save(PrefixEffect.create(
                candidate.code(),
                candidate.name(),
                candidate.magicGrade(),
                candidate.repeatable(),
                candidate.applicableRaw(),
                candidate.exclusiveRequirementRaw(),
                candidate.applicableItemNames(),
                candidate.uniquePossessionLimit(),
                candidate.effect(),
                candidate.sourceFile(),
                candidate.sourceRecordNumber(),
                candidate.displayOrder(),
                candidate.active()
        ));
        return true;
    }

    private ParsedItemCsv parseFiles(List<MultipartFile> files) {
        validateFiles(files);
        return ItemCsvParser.parse(files.stream()
                .map(this::toCsvFile)
                .toList());
    }

    private CsvFile toCsvFile(MultipartFile file) {
        try {
            return new CsvFile(originalFilename(file), new String(file.getBytes(), StandardCharsets.UTF_8));
        } catch (IOException exception) {
            throw new BusinessRuleViolationException("failed to read item csv");
        }
    }

    private void validateFiles(List<MultipartFile> files) {
        if (files == null || files.isEmpty()) {
            throw new BusinessRuleViolationException("csv files are required");
        }
        for (MultipartFile file : files) {
            if (file == null || file.isEmpty()) {
                throw new BusinessRuleViolationException("csv file is required");
            }
            String filename = originalFilename(file);
            if (!filename.toLowerCase(Locale.ROOT).endsWith(".csv")) {
                throw new BusinessRuleViolationException("csv files must have .csv extension");
            }
        }
    }

    private String originalFilename(MultipartFile file) {
        String filename = file.getOriginalFilename();
        return filename == null || filename.isBlank() ? "items.csv" : filename;
    }
}
