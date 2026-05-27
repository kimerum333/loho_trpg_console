package com.loho.trpgconsole.talent.domain;

public enum TalentPropAttribute {
    MAGIC("마법"),
    MACHINE("기계"),
    NATURAL("천연");

    private final String displayName;

    TalentPropAttribute(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
