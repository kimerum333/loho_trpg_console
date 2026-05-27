package com.loho.trpgconsole.talent.presentation;

import java.util.List;
import java.util.UUID;

import com.loho.trpgconsole.talent.domain.TalentAttackType;
import com.loho.trpgconsole.talent.domain.TalentCheckStat;
import com.loho.trpgconsole.talent.domain.TalentCheckType;
import com.loho.trpgconsole.talent.domain.TalentEntryType;
import com.loho.trpgconsole.talent.domain.TalentKind;
import com.loho.trpgconsole.talent.domain.TalentRangeType;
import com.loho.trpgconsole.talent.domain.TalentTargetSelection;
import com.loho.trpgconsole.talent.domain.TalentTargetType;
import com.loho.trpgconsole.talent.domain.TalentTiming;
import com.loho.trpgconsole.talent.domain.TalentUsageLimitFormula;
import com.loho.trpgconsole.talent.domain.TalentUsageLimitType;

import jakarta.validation.Valid;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;

public record TalentRequest(
        @NotBlank
        @Size(max = 50)
        String code,

        @NotBlank
        @Size(max = 100)
        String name,

        @NotNull
        TalentEntryType entryType,

        @Min(1)
        @Max(5)
        int maxSr,

        @NotNull
        TalentTiming timing,

        @Size(max = 100)
        String timingRaw,

        @NotNull
        TalentCheckType checkType,

        @Size(max = 100)
        String checkRaw,

        TalentCheckStat myContestStat,

        @Size(max = 50)
        String myCheckModifier,

        TalentCheckStat opponentContestStat,

        @Size(max = 50)
        String opponentCheckModifier,

        @NotNull
        TalentRangeType rangeType,

        @Size(max = 100)
        String rangeRaw,

        @Min(1)
        Integer rangeSquares,

        @Size(max = 50)
        String rangeFormula,

        @NotNull
        TalentTargetType targetType,

        @Size(max = 100)
        String targetRaw,

        @Min(1)
        Integer targetNumber,

        @Size(max = 50)
        String targetFormula,

        TalentTargetSelection targetSelection,

        @PositiveOrZero
        int hateCost,

        @PositiveOrZero
        int fateCost,

        @Size(max = 255)
        String costRaw,

        boolean trainingTalent,

        @NotNull
        TalentKind talentKind,

        @NotNull
        TalentAttackType attackType,

        @NotNull
        TalentUsageLimitType usageLimitType,

        TalentUsageLimitFormula usageLimitFormula,

        @Min(1)
        Integer usageLimitNumber,

        @Size(max = 100)
        String usageLimitRaw,

        @NotBlank
        @Size(max = 20000)
        String description,

        @Min(1)
        int displayOrder,

        boolean active,

        @Size(max = 30)
        List<@NotBlank @Size(max = 50) String> tags,

        @Size(max = 10)
        List<@Valid TalentAcquisitionRestrictionRequest> acquisitionRestrictions,

        @Size(max = 20)
        List<@Valid TalentPropRequest> props,

        @Size(max = 20)
        List<@NotNull UUID> grantedExPowerIds
) {

    public TalentRequest(
            String code,
            String name,
            TalentEntryType entryType,
            int maxSr,
            TalentTiming timing,
            TalentCheckType checkType,
            TalentCheckStat myContestStat,
            TalentCheckStat opponentContestStat,
            TalentRangeType rangeType,
            Integer rangeSquares,
            TalentTargetType targetType,
            Integer targetNumber,
            TalentTargetSelection targetSelection,
            int hateCost,
            int fateCost,
            boolean trainingTalent,
            TalentKind talentKind,
            TalentAttackType attackType,
            TalentUsageLimitType usageLimitType,
            TalentUsageLimitFormula usageLimitFormula,
            Integer usageLimitNumber,
            String description,
            int displayOrder,
            boolean active,
            List<TalentPropRequest> props,
            List<UUID> grantedExPowerIds
    ) {
        this(
                code,
                name,
                entryType,
                maxSr,
                timing,
                null,
                checkType,
                null,
                myContestStat,
                null,
                opponentContestStat,
                null,
                rangeType,
                null,
                rangeSquares,
                null,
                targetType,
                null,
                targetNumber,
                null,
                targetSelection,
                hateCost,
                fateCost,
                null,
                trainingTalent,
                talentKind,
                attackType,
                usageLimitType,
                usageLimitFormula,
                usageLimitNumber,
                null,
                description,
                displayOrder,
                active,
                List.of(),
                List.of(),
                props,
                grantedExPowerIds
        );
    }
}
