package com.loho.trpgconsole.talent.domain;

public enum TalentCheckStat {
    HIT("명중"),
    DODGE("회피"),
    RESISTANCE("저항"),
    ATHLETICS("운동"),
    ENDURANCE("내구"),
    DISPEL("해제"),
    OPERATE("조작"),
    PERCEPTION("지각"),
    NEGOTIATION("교섭"),
    ANALYSIS("해석"),
    KNOWLEDGE("지식"),
    IDENTIFICATION_DIFFICULTY("식별난이도"),
    TEXT("본문");

    private final String displayName;

    TalentCheckStat(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
