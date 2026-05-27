package com.loho.trpgconsole.character.presentation;

import java.util.List;
import java.util.UUID;

import com.loho.trpgconsole.character.application.CharacterProfileCommand;
import com.loho.trpgconsole.character.domain.CharacterGender;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record SaveCharacterProfileRequest(
        @NotBlank
        @Size(max = 50)
        String nickname,

        @NotBlank
        @Size(max = 50)
        String realName,

        @Min(1)
        @Max(100)
        int level,

        @Min(0)
        @Max(2)
        int epicLevel,

        @Min(1)
        @Max(30)
        int cr,

        @NotNull
        CharacterGender gender,

        @NotBlank
        @Size(max = 50)
        String age,

        @NotBlank
        @Size(max = 50)
        String raceCode,

        @NotBlank
        @Size(max = 50)
        String characterClassCode,

        @NotBlank
        @Size(max = 50)
        String subclassCode,

        @NotBlank
        @Size(max = 50)
        String creedCode,

        @Size(max = 50)
        String customCreedName,

        @Size(max = 50)
        String customCreedTag,

        @Size(max = 255)
        String customCreedSummary,

        @Size(max = 10000)
        String customCreedDescription,

        UUID portraitImageId,

        @Size(max = 2048)
        String fullPortraitUrl,

        @Size(max = 2048)
        String thumbnailPortraitUrl,

        @Size(max = 20)
        List<@NotBlank @Size(max = 30) String> customTags,

        @NotBlank
        @Size(max = 20000)
        String backstory
) {

    public CharacterProfileCommand toCommand() {
        return new CharacterProfileCommand(
                nickname,
                realName,
                level,
                epicLevel,
                cr,
                gender,
                age,
                raceCode,
                characterClassCode,
                subclassCode,
                creedCode,
                customCreedName,
                customCreedTag,
                customCreedSummary,
                customCreedDescription,
                portraitImageId,
                fullPortraitUrl,
                thumbnailPortraitUrl,
                customTags,
                backstory
        );
    }
}
