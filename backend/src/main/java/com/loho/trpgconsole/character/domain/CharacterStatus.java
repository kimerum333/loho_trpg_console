package com.loho.trpgconsole.character.domain;

public enum CharacterStatus {
    PROFILE_DRAFT("프로필 작성중"),
    PROFILE_SUBMITTED("프로필 승인 대기중"),
    PROFILE_REJECTED("프로필 반려"),
    SHEET_DRAFT("시트 작성중"),
    DELETE_PENDING("삭제 대기중"),
    ARCHIVED("아카이브");

    private final String displayName;

    CharacterStatus(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }

    public boolean canEditProfile() {
        return this == PROFILE_DRAFT || this == PROFILE_REJECTED;
    }

    public boolean canSubmitProfile() {
        return this == PROFILE_DRAFT || this == PROFILE_REJECTED;
    }

    public boolean canRequestDeletion() {
        return this != DELETE_PENDING && this != ARCHIVED;
    }
}
