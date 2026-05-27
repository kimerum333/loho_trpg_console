package com.loho.trpgconsole.character.presentation;

import java.util.UUID;

import com.loho.trpgconsole.character.domain.Creed;

public record CreedResponse(
        UUID id,
        String code,
        String name,
        CreedTagResponse tag,
        String summary,
        String description,
        int displayOrder
) {

    public static CreedResponse from(Creed creed) {
        return new CreedResponse(
                creed.getId(),
                creed.getCode(),
                creed.getName(),
                CreedTagResponse.from(creed.getCreedTag()),
                creed.getSummary(),
                creed.getDescription(),
                creed.getDisplayOrder()
        );
    }
}

