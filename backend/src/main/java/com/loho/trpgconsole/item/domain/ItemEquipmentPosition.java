package com.loho.trpgconsole.item.domain;

public enum ItemEquipmentPosition {
    ONE_HAND("한손"),
    TWO_HANDS("양손"),
    SUPPORT("보조장비"),
    LIGHT_ARMOR("연갑"),
    MEDIUM_ARMOR("경갑"),
    HEAVY_ARMOR("중갑"),
    HEAD("머리"),
    LEGS("다리"),
    ARMS("팔"),
    CLOAK("외투"),
    BAG("가방");

    private final String displayName;

    ItemEquipmentPosition(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
