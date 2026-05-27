package com.loho.trpgconsole.talent.domain;

public enum TalentUsageLimitType {
    SCENARIO("시나리오"),
    SCENE("장면"),
    ROUND("라운드"),
    UNLIMITED("무제한");

    private final String displayName;

    TalentUsageLimitType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
