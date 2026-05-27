package com.loho.trpgconsole.character.domain;

import java.util.Arrays;
import java.util.List;

public enum ClassArchetype {
    WARRIOR("전사직", 1),
    HEALER("회복직", 2),
    WEAPON_ATTACKER("무기공격직", 3),
    MAGIC_ATTACKER("마법공격직", 4);

    private final String displayName;
    private final int displayOrder;

    ClassArchetype(String displayName, int displayOrder) {
        this.displayName = displayName;
        this.displayOrder = displayOrder;
    }

    public String getDisplayName() {
        return displayName;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public static List<ClassArchetype> orderedValues() {
        return Arrays.stream(values())
                .sorted((left, right) -> Integer.compare(left.displayOrder, right.displayOrder))
                .toList();
    }
}

