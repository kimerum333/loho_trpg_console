package com.lohocms.character.presentation;

import java.util.UUID;

import com.lohocms.character.domain.CharacterClass;
import com.lohocms.character.domain.ClassArchetype;

public record CharacterClassResponse(
        UUID id,
        String code,
        String name,
        String description,
        ClassArchetype archetype,
        String archetypeName,
        int displayOrder
) {

    public static CharacterClassResponse from(CharacterClass characterClass) {
        return new CharacterClassResponse(
                characterClass.getId(),
                characterClass.getCode(),
                characterClass.getName(),
                characterClass.getDescription(),
                characterClass.getArchetype(),
                characterClass.getArchetype().getDisplayName(),
                characterClass.getDisplayOrder()
        );
    }
}
