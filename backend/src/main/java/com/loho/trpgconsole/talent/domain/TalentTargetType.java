package com.loho.trpgconsole.talent.domain;

public enum TalentTargetType {
    SELF("자신"),
    UNITS("n 체"),
    AREA("범위"),
    WIDE_AREA("광범위 n"),
    LINE("직선 n"),
    TEXT("본문");

    private final String displayName;

    TalentTargetType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
