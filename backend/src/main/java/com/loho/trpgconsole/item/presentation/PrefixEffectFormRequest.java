package com.loho.trpgconsole.item.presentation;

import java.util.List;

import com.loho.trpgconsole.item.application.PrefixEffectCommand;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

/**
 * The editable prefix effect payload, shared by member submission, admin
 * approval (with edits), and admin direct creation.
 */
public record PrefixEffectFormRequest(
        @NotBlank
        @Size(max = 100)
        String name,

        @Min(0)
        @Max(99)
        int magicGrade,

        boolean repeatable,

        @NotBlank
        @Size(max = 255)
        String applicableRaw,

        @Size(max = 100)
        String exclusiveRequirementRaw,

        List<String> applicableItemNames,

        boolean uniquePossessionLimit,

        @NotBlank
        String effect
) {

    public PrefixEffectCommand toCommand() {
        return new PrefixEffectCommand(
                name,
                magicGrade,
                repeatable,
                applicableRaw,
                exclusiveRequirementRaw,
                applicableItemNames == null ? List.of() : applicableItemNames,
                uniquePossessionLimit,
                effect
        );
    }
}
