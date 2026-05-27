package com.loho.trpgconsole.talent.domain;

public enum TalentCheckType {
    TEXT("본문"),
    AUTOMATIC_SUCCESS("자동 성공"),
    CONTEST("대결"),
    BASIC("기본"),
    NONE("판정 없음");

    private final String displayName;

    TalentCheckType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
