package com.loho.trpgconsole.item.domain;

public enum ItemSourceRowKind {
    STANDARD("표준"),
    SHIFTED_SUMMON("밀린 소환");

    private final String displayName;

    ItemSourceRowKind(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
