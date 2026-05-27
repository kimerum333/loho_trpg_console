package com.loho.trpgconsole.talent.domain;

public enum TalentTargetSelection {
    SELECTIVE("선택"),
    INDISCRIMINATE("무차별");

    private final String displayName;

    TalentTargetSelection(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
