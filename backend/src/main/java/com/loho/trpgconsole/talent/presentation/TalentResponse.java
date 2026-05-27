package com.loho.trpgconsole.talent.presentation;

import java.util.Comparator;
import java.util.List;
import java.util.UUID;

import com.loho.trpgconsole.talent.domain.Talent;
import com.loho.trpgconsole.talent.domain.TalentAttackType;
import com.loho.trpgconsole.talent.domain.TalentCheckStat;
import com.loho.trpgconsole.talent.domain.TalentCheckType;
import com.loho.trpgconsole.talent.domain.TalentEntryType;
import com.loho.trpgconsole.talent.domain.TalentGrantedExPower;
import com.loho.trpgconsole.talent.domain.TalentKind;
import com.loho.trpgconsole.talent.domain.TalentRangeType;
import com.loho.trpgconsole.talent.domain.TalentTargetSelection;
import com.loho.trpgconsole.talent.domain.TalentTargetType;
import com.loho.trpgconsole.talent.domain.TalentTiming;
import com.loho.trpgconsole.talent.domain.TalentUsageLimitFormula;
import com.loho.trpgconsole.talent.domain.TalentUsageLimitType;

public record TalentResponse(
        UUID id,
        String code,
        String name,
        TalentEntryType entryType,
        String entryTypeName,
        int maxSr,
        TalentTiming timing,
        String timingName,
        String timingRaw,
        TalentCheckType checkType,
        String checkTypeName,
        String checkRaw,
        TalentCheckStat myContestStat,
        String myContestStatName,
        String myCheckModifier,
        TalentCheckStat opponentContestStat,
        String opponentContestStatName,
        String opponentCheckModifier,
        TalentRangeType rangeType,
        String rangeTypeName,
        String rangeRaw,
        Integer rangeSquares,
        String rangeFormula,
        TalentTargetType targetType,
        String targetTypeName,
        String targetRaw,
        Integer targetNumber,
        String targetFormula,
        TalentTargetSelection targetSelection,
        String targetSelectionName,
        int hateCost,
        int fateCost,
        String costRaw,
        boolean trainingTalent,
        TalentKind talentKind,
        String talentKindName,
        TalentAttackType attackType,
        String attackTypeName,
        TalentUsageLimitType usageLimitType,
        String usageLimitTypeName,
        TalentUsageLimitFormula usageLimitFormula,
        String usageLimitFormulaName,
        Integer usageLimitNumber,
        String usageLimitRaw,
        String description,
        int displayOrder,
        boolean active,
        List<String> tags,
        List<TalentAcquisitionRestrictionResponse> acquisitionRestrictions,
        List<TalentPropResponse> props,
        List<TalentInlineResponse> grantedExPowers
) {

    public static TalentResponse from(Talent talent) {
        return new TalentResponse(
                talent.getId(),
                talent.getCode(),
                talent.getName(),
                talent.getEntryType(),
                talent.getEntryType().getDisplayName(),
                talent.getMaxSr(),
                talent.getTiming(),
                talent.getTiming().getDisplayName(),
                talent.getTimingRaw(),
                talent.getCheckType(),
                talent.getCheckType().getDisplayName(),
                talent.getCheckRaw(),
                talent.getMyContestStat(),
                talent.getMyContestStat() == null ? null : talent.getMyContestStat().getDisplayName(),
                talent.getMyCheckModifier(),
                talent.getOpponentContestStat(),
                talent.getOpponentContestStat() == null ? null : talent.getOpponentContestStat().getDisplayName(),
                talent.getOpponentCheckModifier(),
                talent.getRangeType(),
                talent.getRangeType().getDisplayName(),
                talent.getRangeRaw(),
                talent.getRangeSquares(),
                talent.getRangeFormula(),
                talent.getTargetType(),
                talent.getTargetType().getDisplayName(),
                talent.getTargetRaw(),
                talent.getTargetNumber(),
                talent.getTargetFormula(),
                talent.getTargetSelection(),
                talent.getTargetSelection() == null ? null : talent.getTargetSelection().getDisplayName(),
                talent.getHateCost(),
                talent.getFateCost(),
                talent.getCostRaw(),
                talent.isTrainingTalent(),
                talent.getTalentKind(),
                talent.getTalentKind().getDisplayName(),
                talent.getAttackType(),
                talent.getAttackType().getDisplayName(),
                talent.getUsageLimitType(),
                talent.getUsageLimitType().getDisplayName(),
                talent.getUsageLimitFormula(),
                talent.getUsageLimitFormula() == null ? null : talent.getUsageLimitFormula().getDisplayName(),
                talent.getUsageLimitNumber(),
                talent.getUsageLimitRaw(),
                talent.getDescription(),
                talent.getDisplayOrder(),
                talent.isActive(),
                talent.getTags().stream()
                        .map(tag -> tag.getName())
                        .toList(),
                talent.getAcquisitionRestrictions().stream()
                        .map(TalentAcquisitionRestrictionResponse::from)
                        .toList(),
                talent.getProps().stream()
                        .map(TalentPropResponse::from)
                        .toList(),
                talent.getGrantedExPowers().stream()
                        .sorted(Comparator.comparingInt(TalentGrantedExPower::getDisplayOrder))
                        .map(link -> TalentInlineResponse.from(link.getExPower()))
                        .toList()
        );
    }
}
