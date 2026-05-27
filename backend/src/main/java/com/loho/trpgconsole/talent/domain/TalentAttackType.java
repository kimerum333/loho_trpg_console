package com.loho.trpgconsole.talent.domain;

public enum TalentAttackType {
    MELEE_ATTACK("백병공격"),
    WEAPON_ATTACK("무기공격"),
    SHOOTING_ATTACK("사격공격"),
    MAGIC_ATTACK("마법공격"),
    SPECIAL_ATTACK("특수공격"),
    NOT_ATTACK("공격 아님");

    private final String displayName;

    TalentAttackType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
