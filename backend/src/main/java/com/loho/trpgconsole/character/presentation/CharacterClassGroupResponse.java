package com.loho.trpgconsole.character.presentation;

import java.util.List;

import com.loho.trpgconsole.character.domain.ClassArchetype;

public record CharacterClassGroupResponse(
        ClassArchetype archetype,
        String archetypeName,
        int displayOrder,
        List<CharacterClassResponse> classes
) {

    public static CharacterClassGroupResponse of(ClassArchetype archetype, List<CharacterClassResponse> classes) {
        return new CharacterClassGroupResponse(
                archetype,
                archetype.getDisplayName(),
                archetype.getDisplayOrder(),
                classes
        );
    }
}

