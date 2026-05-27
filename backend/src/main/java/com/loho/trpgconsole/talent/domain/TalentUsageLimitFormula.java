package com.loho.trpgconsole.talent.domain;

public enum TalentUsageLimitFormula {
    FIXED("n회"),
    SR_PLUS_FIXED("SR+n회"),
    SR("SR회"),
    SR_TIMES_FIXED("SR*n회");

    private final String displayName;

    TalentUsageLimitFormula(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
