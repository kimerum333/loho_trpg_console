package com.loho.trpgconsole.talent.presentation;

import com.loho.trpgconsole.talent.domain.TalentPropAttribute;
import com.loho.trpgconsole.talent.domain.TalentPropType;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record TalentPropRequest(
        @Size(max = 50)
        String propCode,

        @NotBlank
        @Size(max = 100)
        String name,

        @Min(1)
        Integer pr,

        @Size(max = 100)
        String prFormula,

        @NotNull
        TalentPropType propType,

        @NotNull
        TalentPropAttribute attribute,

        boolean destructible,

        boolean trap,

        @Min(1)
        Integer disarmDifficulty,

        @Min(1)
        Integer analysisDifficulty,

        @NotBlank
        @Size(max = 20000)
        String description,

        @Size(max = 20000)
        String rawText,

        @Min(1)
        int displayOrder
) {

    public TalentPropRequest(
            String name,
            Integer pr,
            TalentPropType propType,
            TalentPropAttribute attribute,
            boolean destructible,
            boolean trap,
            Integer disarmDifficulty,
            Integer analysisDifficulty,
            String description,
            int displayOrder
    ) {
        this(
                null,
                name,
                pr,
                null,
                propType,
                attribute,
                destructible,
                trap,
                disarmDifficulty,
                analysisDifficulty,
                description,
                null,
                displayOrder
        );
    }
}
