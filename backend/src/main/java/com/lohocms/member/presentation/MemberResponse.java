package com.lohocms.member.presentation;

import java.time.Instant;
import java.util.UUID;

import com.lohocms.member.domain.Member;
import com.lohocms.member.domain.MemberRole;
import com.lohocms.member.domain.MemberStatus;

public record MemberResponse(
        UUID id,
        String email,
        String displayName,
        MemberRole role,
        MemberStatus status,
        int characterSlotLimit,
        Instant createdAt,
        Instant updatedAt
) {

    public static MemberResponse from(Member member) {
        return new MemberResponse(
                member.getId(),
                member.getEmail(),
                member.getDisplayName(),
                member.getRole(),
                member.getStatus(),
                member.getCharacterSlotLimit(),
                member.getCreatedAt(),
                member.getUpdatedAt()
        );
    }
}

