package com.loho.trpgconsole.talent.domain;

public enum TalentAcquisitionRestrictionType {
    COMMON("공통"),
    ARCHETYPE("아키타입"),
    MAIN_CLASS("메인 클래스"),
    RACE("종족"),
    SUBCLASS("서브클래스"),
    TEXT("텍스트");

    private final String displayName;

    TalentAcquisitionRestrictionType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
