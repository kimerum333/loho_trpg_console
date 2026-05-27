package com.loho.trpgconsole.character.presentation;

import com.loho.trpgconsole.character.domain.PlayerCharacter;

public record CustomCreedResponse(
        String name,
        String tag,
        String summary,
        String description
) {

    public static CustomCreedResponse from(PlayerCharacter character) {
        if (character.getCustomCreedName() == null) {
            return null;
        }
        return new CustomCreedResponse(
                character.getCustomCreedName(),
                character.getCustomCreedTag(),
                character.getCustomCreedSummary(),
                character.getCustomCreedDescription()
        );
    }
}
