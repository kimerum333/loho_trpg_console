package com.loho.trpgconsole.item.presentation;

import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import com.loho.trpgconsole.item.domain.PrefixEffect;
import com.loho.trpgconsole.member.domain.Member;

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
        Integer sourceRecordNumber,
        String submittedByDisplayName,
        String approvedByDisplayName,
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
                displayName(prefixEffect.getSubmittedBy()),
                displayName(prefixEffect.getApprovedBy()),
                prefixEffect.getDisplayOrder(),
                prefixEffect.isActive()
        );
    }

    private static String displayName(Member member) {
        return member == null ? null : member.getDisplayName();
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
