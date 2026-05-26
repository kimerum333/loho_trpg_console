package com.lohocms.item.presentation;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import com.lohocms.item.domain.PrefixEffect;

public record PrefixEffectResponse(
        UUID id,
        String code,
        String name,
        int magicGrade,
        boolean repeatable,
        String applicableRaw,
        String exclusiveRequirementRaw,
        List<String> applicableItemNames,
        boolean uniquePossessionLimit,
        String effect,
        String sourceFile,
        int sourceRecordNumber,
        int displayOrder,
        boolean active
) {

    public static PrefixEffectResponse from(PrefixEffect prefixEffect) {
        return new PrefixEffectResponse(
                prefixEffect.getId(),
                prefixEffect.getCode(),
                prefixEffect.getName(),
                prefixEffect.getMagicGrade(),
                prefixEffect.isRepeatable(),
                prefixEffect.getApplicableRaw(),
                prefixEffect.getExclusiveRequirementRaw(),
                parseNames(prefixEffect.getApplicableItemNames()),
                prefixEffect.isUniquePossessionLimit(),
                prefixEffect.getEffect(),
                prefixEffect.getSourceFile(),
                prefixEffect.getSourceRecordNumber(),
                prefixEffect.getDisplayOrder(),
                prefixEffect.isActive()
        );
    }

    private static List<String> parseNames(String names) {
        if (names == null || names.isBlank()) {
            return List.of();
        }
        return Arrays.stream(names.split(","))
                .map(String::strip)
                .filter(name -> !name.isBlank())
                .toList();
    }
}
