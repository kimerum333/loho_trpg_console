package com.loho.trpgconsole.character.presentation;

import java.util.UUID;

import com.loho.trpgconsole.character.domain.Race;

public record RaceResponse(
        UUID id,
        String code,
        String name,
        String description,
        int displayOrder
) {

    public static RaceResponse from(Race race) {
        return new RaceResponse(
                race.getId(),
                race.getCode(),
                race.getName(),
                race.getDescription(),
                race.getDisplayOrder()
        );
    }
}
