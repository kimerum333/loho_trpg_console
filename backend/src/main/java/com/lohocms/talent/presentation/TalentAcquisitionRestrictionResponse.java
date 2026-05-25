package com.lohocms.talent.presentation;

import java.util.UUID;

import com.lohocms.talent.domain.TalentAcquisitionRestriction;
import com.lohocms.talent.domain.TalentAcquisitionRestrictionType;

public record TalentAcquisitionRestrictionResponse(
        UUID id,
        TalentAcquisitionRestrictionType restrictionType,
        String restrictionTypeName,
        String referenceCode,
        String displayText,
        String rawText,
        int displayOrder
) {

    public static TalentAcquisitionRestrictionResponse from(TalentAcquisitionRestriction restriction) {
        return new TalentAcquisitionRestrictionResponse(
                restriction.getId(),
                restriction.getRestrictionType(),
                restriction.getRestrictionType().getDisplayName(),
                restriction.getReferenceCode(),
                restriction.getDisplayText(),
                restriction.getRawText(),
                restriction.getDisplayOrder()
        );
    }
}
