package com.loho.trpgconsole.character.application;

import java.util.List;
import java.util.UUID;

import com.loho.trpgconsole.character.domain.CharacterGender;

public record CharacterProfileCommand(
        String nickname,
        String realName,
        int level,
        int epicLevel,
        int cr,
        CharacterGender gender,
        String age,
        String raceCode,
        String characterClassCode,
        String subclassCode,
        String creedCode,
        String customCreedName,
        String customCreedTag,
        String customCreedSummary,
        String customCreedDescription,
        UUID portraitImageId,
        String fullPortraitUrl,
        String thumbnailPortraitUrl,
        List<String> customTags,
        String backstory
) {
}
