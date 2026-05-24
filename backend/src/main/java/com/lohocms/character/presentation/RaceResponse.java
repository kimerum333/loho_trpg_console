package com.lohocms.character.presentation;

import java.util.UUID;

import com.lohocms.character.domain.Race;

public record RaceResponse(
        UUID id,
        String code,
        String name,
        int displayOrder
) {

    public static RaceResponse from(Race race) {
        return new RaceResponse(
                race.getId(),
                race.getCode(),
                race.getName(),
                race.getDisplayOrder()
        );
    }
}

