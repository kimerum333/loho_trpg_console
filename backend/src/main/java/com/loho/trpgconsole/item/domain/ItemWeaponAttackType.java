package com.loho.trpgconsole.item.domain;

public enum ItemWeaponAttackType {
    MELEE("백병"),
    RANGED("사격");

    private final String displayName;

    ItemWeaponAttackType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
