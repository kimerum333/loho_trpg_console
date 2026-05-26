package com.lohocms.item.presentation;

import java.util.UUID;

import com.lohocms.item.domain.PrefixEffect;

public record PrefixEffectResponse(
        UUID id,
        String code,
        String name,
        int magicGrade,
        boolean repeatable,
        String applicableRaw,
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
                prefixEffect.getEffect(),
                prefixEffect.getSourceFile(),
                prefixEffect.getSourceRecordNumber(),
                prefixEffect.getDisplayOrder(),
                prefixEffect.isActive()
        );
    }
}
