package com.loho.trpgconsole.item.presentation;

import java.util.UUID;

import com.loho.trpgconsole.item.domain.ItemRelatedPower;

public record ItemRelatedPowerResponse(
        UUID id,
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

    public static ItemRelatedPowerResponse from(ItemRelatedPower power) {
        return new ItemRelatedPowerResponse(
                power.getId(),
                power.getName(),
                power.getTimingRaw(),
                power.getTargetRaw(),
                power.getRangeRaw(),
                power.getCheckRaw(),
                power.getCostRaw(),
                power.getTagsRaw(),
                power.getEffect(),
                power.getDisplayOrder()
        );
    }
}
