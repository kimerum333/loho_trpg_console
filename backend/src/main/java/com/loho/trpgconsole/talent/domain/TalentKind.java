package com.loho.trpgconsole.talent.domain;

public enum TalentKind {
    COMBAT("전투"),
    GENERAL("일반");

    private final String displayName;

    TalentKind(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
