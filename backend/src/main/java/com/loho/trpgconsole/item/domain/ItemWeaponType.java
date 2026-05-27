package com.loho.trpgconsole.item.domain;

public enum ItemWeaponType {
    SWORD("검"),
    MACE_AXE("둔기/도끼"),
    STAFF("지팡이"),
    KATANA("카타나"),
    WHIP("채찍"),
    THROWN("투척"),
    BOW("활"),
    SPEAR("창"),
    CROSSBOW("쇠뇌"),
    MARTIAL("격투");

    private final String displayName;

    ItemWeaponType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
