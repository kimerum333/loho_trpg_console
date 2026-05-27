package com.loho.trpgconsole.character.presentation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectCharacterProfileRequest(
        @NotBlank
        @Size(max = 1000)
        String reason
) {
}
