package com.loho.trpgconsole.talent.domain;

public enum TalentEntryType {
    STANDARD("특기"),
    EX_POWER("EX 파워");

    private final String displayName;

    TalentEntryType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
