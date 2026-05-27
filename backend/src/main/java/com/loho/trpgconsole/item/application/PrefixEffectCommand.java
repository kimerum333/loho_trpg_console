package com.loho.trpgconsole.item.application;

import java.util.List;

/**
 * The editable payload of a prefix effect, shared by member submission, admin
 * approval (with edits), and admin direct creation. The frontend composes
 * {@code applicableRaw} and {@code applicableItemNames} from its input modes;
 * the backend only stores them.
 */
public record PrefixEffectCommand(
        String name,
        int magicGrade,
        boolean repeatable,
        String applicableRaw,
        String exclusiveRequirementRaw,
        List<String> applicableItemNames,
        boolean uniquePossessionLimit,
        String effect
) {
}
