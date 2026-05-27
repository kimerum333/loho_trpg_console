package com.loho.trpgconsole.talent.domain;

public enum TalentPropType {
    TERRAIN("지형"),
    SPACE("공간"),
    OBJECT("오브젝트"),
    WALL("벽"),
    SCENE_EFFECT("장면 이펙트");

    private final String displayName;

    TalentPropType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
