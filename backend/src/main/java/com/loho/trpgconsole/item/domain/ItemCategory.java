package com.loho.trpgconsole.item.domain;

public enum ItemCategory {
    WEAPON("무기"),
    ARMOR("방어구"),
    SUPPORT("보조장비"),
    MAGIC_TOOL("마법도구"),
    SUMMON("소환"),
    CONSUMABLE("소모품"),
    STORAGE("수납아이템"),
    SERVICE("서비스"),
    OTHER("기타");

    private final String displayName;

    ItemCategory(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
