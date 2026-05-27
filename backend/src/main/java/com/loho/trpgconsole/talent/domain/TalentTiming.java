package com.loho.trpgconsole.talent.domain;

public enum TalentTiming {
    ALWAYS("항상"),
    TEXT("본문"),
    ACTION("행동"),
    BRIEFING("브리핑"),
    PRE_PLAY("프리플레이"),
    INITIATIVE("이니셔티브"),
    SETUP("셋업"),
    MOVE("무브"),
    MINOR("마이너"),
    MAJOR("메이저"),
    CLEANUP("클린업"),
    BEFORE_CHECK("판정 직전"),
    AFTER_CHECK("판정 직후"),
    DAMAGE_ROLL("데미지 롤"),
    BEFORE_DAMAGE_APPLY("데미지 적용 직전"),
    AFTER_DAMAGE_APPLY("데미지 적용 직후"),
    INSTANT("인스턴트"),
    REST_TIME("레스트타임");

    private final String displayName;

    TalentTiming(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
