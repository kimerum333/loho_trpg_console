package com.loho.trpgconsole.item.domain;

public enum PrefixSubmissionStatus {
    SUBMITTED("승인 대기중"),
    APPROVED("승인됨"),
    REJECTED("반려됨");

    private final String displayName;

    PrefixSubmissionStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean isPending() {
        return this == SUBMITTED;
    }
}
