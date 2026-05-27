package com.loho.trpgconsole.item.presentation;

import java.util.List;
import java.util.UUID;

import com.loho.trpgconsole.item.domain.Item;
import com.loho.trpgconsole.item.domain.ItemCategory;
import com.loho.trpgconsole.item.domain.ItemEquipmentPosition;
import com.loho.trpgconsole.item.domain.ItemSourceRowKind;
import com.loho.trpgconsole.item.domain.ItemWeaponAttackType;
import com.loho.trpgconsole.item.domain.ItemWeaponType;

public record ItemResponse(
        UUID id,
        String code,
        String name,
        ItemCategory category,
        String categoryName,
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
        String equipmentPositionName,
        ItemWeaponType weaponType,
        String weaponTypeName,
        ItemWeaponAttackType weaponAttackType,
        String weaponAttackTypeName,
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
        String sourceRowKindName,
        int displayOrder,
        boolean active,
        List<String> tags,
        List<ItemRelatedPowerResponse> relatedPowers
) {

    public static ItemResponse from(Item item) {
        return new ItemResponse(
                item.getId(),
                item.getCode(),
                item.getName(),
                item.getCategory(),
                item.getCategory().getDisplayName(),
                item.getCategoryRaw(),
                item.getRank(),
                item.getMagicGrade(),
                item.getTimingRaw(),
                item.getTargetRaw(),
                item.getRangeRaw(),
                item.getCheckRaw(),
                item.getCostRaw(),
                item.getPrice(),
                item.getPriceRaw(),
                item.getEffect(),
                item.getFlavorText(),
                item.getEventName(),
                item.getEquipmentPosition(),
                item.getEquipmentPosition() == null ? null : item.getEquipmentPosition().getDisplayName(),
                item.getWeaponType(),
                item.getWeaponType() == null ? null : item.getWeaponType().getDisplayName(),
                item.getWeaponAttackType(),
                item.getWeaponAttackType() == null ? null : item.getWeaponAttackType().getDisplayName(),
                item.isLightweight(),
                item.isShield(),
                item.isInstrument(),
                item.isNotForSale(),
                item.isTradeLocked(),
                item.getAttackPower(),
                item.getExtraAttackPower(),
                item.getHitModifier(),
                item.getPhysicalDefense(),
                item.getMagicalDefense(),
                item.getMagicPower(),
                item.getExtraMagicPower(),
                item.getActionModifier(),
                item.getSourceFile(),
                item.getSourceRecordNumber(),
                item.getSourceRowKind(),
                item.getSourceRowKind().getDisplayName(),
                item.getDisplayOrder(),
                item.isActive(),
                item.getTags().stream()
                        .map(tag -> tag.getName())
                        .toList(),
                item.getRelatedPowers().stream()
                        .map(ItemRelatedPowerResponse::from)
                        .toList()
        );
    }
}
