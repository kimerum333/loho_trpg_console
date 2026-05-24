package com.lohocms.character.presentation;

import java.util.UUID;

import com.lohocms.character.domain.CreedTag;

public record CreedTagResponse(
        UUID id,
        String code,
        String name,
        int displayOrder
) {

    public static CreedTagResponse from(CreedTag creedTag) {
        return new CreedTagResponse(
                creedTag.getId(),
                creedTag.getCode(),
                creedTag.getName(),
                creedTag.getDisplayOrder()
        );
    }
}

