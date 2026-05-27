package com.loho.trpgconsole.item.presentation;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RejectPrefixEffectRequest(
        @NotBlank
        @Size(max = 1000)
        String reason
) {
}
