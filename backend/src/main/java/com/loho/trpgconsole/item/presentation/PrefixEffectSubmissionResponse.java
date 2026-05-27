package com.loho.trpgconsole.item.presentation;

import java.time.Instant;
import java.util.Arrays;
import java.util.List;
import java.util.UUID;

import com.loho.trpgconsole.item.domain.PrefixEffectSubmission;
import com.loho.trpgconsole.item.domain.PrefixSubmissionStatus;
import com.loho.trpgconsole.member.domain.Member;

public record PrefixEffectSubmissionResponse(
        UUID id,
        UUID submittedByMemberId,
        String submittedByDisplayName,
        PrefixSubmissionStatus status,
        String statusName,
        String name,
        int magicGrade,
        boolean repeatable,
        String applicableRaw,
        String exclusiveRequirementRaw,
        List<String> applicableItemNames,
        boolean uniquePossessionLimit,
        String effect,
        UUID reviewedByMemberId,
        String reviewedByDisplayName,
        Instant reviewedAt,
        String decisionNote,
        UUID resultingPrefixEffectId,
        Instant createdAt,
        Instant updatedAt
) {

    public static PrefixEffectSubmissionResponse from(PrefixEffectSubmission submission) {
        Member submitter = submission.getSubmittedBy();
        Member reviewer = submission.getReviewedBy();
        return new PrefixEffectSubmissionResponse(
                submission.getId(),
                submitter.getId(),
                submitter.getDisplayName(),
                submission.getStatus(),
                submission.getStatus().getDisplayName(),
                submission.getName(),
                submission.getMagicGrade(),
                submission.isRepeatable(),
                submission.getApplicableRaw(),
                submission.getExclusiveRequirementRaw(),
                parseNames(submission.getApplicableItemNames()),
                submission.isUniquePossessionLimit(),
                submission.getEffect(),
                reviewer == null ? null : reviewer.getId(),
                reviewer == null ? null : reviewer.getDisplayName(),
                submission.getReviewedAt(),
                submission.getDecisionNote(),
                submission.getResultingPrefixEffectId(),
                submission.getCreatedAt(),
                submission.getUpdatedAt()
        );
    }

    private static List<String> parseNames(String names) {
        if (names == null || names.isBlank()) {
            return List.of();
        }
        return Arrays.stream(names.split(","))
                .map(String::strip)
                .filter(name -> !name.isBlank())
                .toList();
    }
}
