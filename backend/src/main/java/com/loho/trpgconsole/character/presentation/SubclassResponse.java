package com.loho.trpgconsole.character.presentation;

import java.util.UUID;

import com.loho.trpgconsole.character.domain.Subclass;

public record SubclassResponse(
        UUID id,
        String code,
        String name,
        String description,
        int displayOrder
) {

    public static SubclassResponse from(Subclass subclass) {
        return new SubclassResponse(
                subclass.getId(),
                subclass.getCode(),
                subclass.getName(),
                subclass.getDescription(),
                subclass.getDisplayOrder()
        );
    }
}
