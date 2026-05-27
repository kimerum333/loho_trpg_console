package com.loho.trpgconsole.character.domain;

public enum CharacterGender {
    MALE("남성"),
    FEMALE("여성");

    private final String displayName;

    CharacterGender(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
