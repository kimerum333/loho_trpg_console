package com.loho.trpgconsole.talent.presentation;

import com.loho.trpgconsole.talent.domain.TalentAcquisitionRestrictionType;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TalentAcquisitionRestrictionRequest(
        @NotNull
        TalentAcquisitionRestrictionType restrictionType,

        @Size(max = 100)
        String referenceCode,

        @NotBlank
        @Size(max = 100)
        String displayText,

        @NotBlank
        @Size(max = 255)
        String rawText,

        @Min(1)
        int displayOrder
) {
}
