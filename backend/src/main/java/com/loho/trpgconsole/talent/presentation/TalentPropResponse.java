package com.loho.trpgconsole.talent.presentation;

import java.util.UUID;

import com.loho.trpgconsole.talent.domain.TalentProp;
import com.loho.trpgconsole.talent.domain.TalentPropAttribute;
import com.loho.trpgconsole.talent.domain.TalentPropType;

public record TalentPropResponse(
        UUID id,
        UUID propMasterId,
        String propMasterCode,
        String name,
        Integer pr,
        String prFormula,
        TalentPropType propType,
        String propTypeName,
        TalentPropAttribute attribute,
        String attributeName,
        boolean destructible,
        boolean trap,
        Integer disarmDifficulty,
        Integer analysisDifficulty,
        String description,
        String rawText,
        int displayOrder
) {

    public static TalentPropResponse from(TalentProp prop) {
        return new TalentPropResponse(
                prop.getId(),
                prop.getPropMasterId(),
                prop.getPropMasterCode(),
                prop.getName(),
                prop.getPr(),
                prop.getPrFormula(),
                prop.getPropType(),
                prop.getPropType().getDisplayName(),
                prop.getAttribute(),
                prop.getAttribute().getDisplayName(),
                prop.isDestructible(),
                prop.isTrap(),
                prop.getDisarmDifficulty(),
                prop.getAnalysisDifficulty(),
                prop.getDescription(),
                prop.getRawText(),
                prop.getDisplayOrder()
        );
    }
}
