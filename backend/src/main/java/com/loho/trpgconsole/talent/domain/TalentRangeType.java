package com.loho.trpgconsole.talent.domain;

public enum TalentRangeType {
    WEAPON("무기"),
    CLOSE("지근"),
    SQUARES("n Sq"),
    TEXT("본문");

    private final String displayName;

    TalentRangeType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
