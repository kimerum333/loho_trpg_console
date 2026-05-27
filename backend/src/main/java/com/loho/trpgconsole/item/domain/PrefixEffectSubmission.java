package com.loho.trpgconsole.item.domain;

import java.time.Instant;
import java.util.UUID;

import com.loho.trpgconsole.member.domain.Member;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

/**
 * A member's proposal to add a prefix effect. The proposed values stay immutable
 * after submission so the applicant's original intent is preserved even when an
 * admin edits the values before approving. The published {@link PrefixEffect}
 * master row is built from the approved values and linked back through
 * {@link #resultingPrefixEffectId}.
 */
@Entity
@Table(name = "prefix_effect_submissions")
public class PrefixEffectSubmission {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submitted_by_member_id", nullable = false)
    private Member submittedBy;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private PrefixSubmissionStatus status;

    @Column(nullable = false, length = 100)
    private String name;

    @Column(nullable = false)
    private int magicGrade;

    @Column(nullable = false)
    private boolean repeatable;

    @Column(nullable = false, length = 255)
    private String applicableRaw;

    @Column(length = 100)
    private String exclusiveRequirementRaw;

    @Column(length = 255)
    private String applicableItemNames;

    @Column(nullable = false)
    private boolean uniquePossessionLimit;

    @Column(nullable = false, columnDefinition = "text")
    private String effect;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "reviewed_by_member_id")
    private Member reviewedBy;

    @Column
    private Instant reviewedAt;

    @Column(length = 1000)
    private String decisionNote;

    @Column
    private UUID resultingPrefixEffectId;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected PrefixEffectSubmission() {
    }

    private PrefixEffectSubmission(Member submittedBy) {
        this.id = UUID.randomUUID();
        this.submittedBy = submittedBy;
        this.status = PrefixSubmissionStatus.SUBMITTED;
    }

    public static PrefixEffectSubmission create(
            Member submittedBy,
            String name,
            int magicGrade,
            boolean repeatable,
            String applicableRaw,
            String exclusiveRequirementRaw,
            String applicableItemNames,
            boolean uniquePossessionLimit,
            String effect
    ) {
        PrefixEffectSubmission submission = new PrefixEffectSubmission(submittedBy);
        submission.name = name;
        submission.magicGrade = magicGrade;
        submission.repeatable = repeatable;
        submission.applicableRaw = applicableRaw;
        submission.exclusiveRequirementRaw = exclusiveRequirementRaw;
        submission.applicableItemNames = applicableItemNames;
        submission.uniquePossessionLimit = uniquePossessionLimit;
        submission.effect = effect;
        return submission;
    }

    public void approve(Member reviewer, UUID resultingPrefixEffectId, String decisionNote) {
        this.status = PrefixSubmissionStatus.APPROVED;
        this.reviewedBy = reviewer;
        this.reviewedAt = Instant.now();
        this.resultingPrefixEffectId = resultingPrefixEffectId;
        this.decisionNote = decisionNote;
    }

    public void reject(Member reviewer, String decisionNote) {
        this.status = PrefixSubmissionStatus.REJECTED;
        this.reviewedBy = reviewer;
        this.reviewedAt = Instant.now();
        this.decisionNote = decisionNote;
    }

    public UUID getId() {
        return id;
    }

    public Member getSubmittedBy() {
        return submittedBy;
    }

    public PrefixSubmissionStatus getStatus() {
        return status;
    }

    public String getName() {
        return name;
    }

    public int getMagicGrade() {
        return magicGrade;
    }

    public boolean isRepeatable() {
        return repeatable;
    }

    public String getApplicableRaw() {
        return applicableRaw;
    }

    public String getExclusiveRequirementRaw() {
        return exclusiveRequirementRaw;
    }

    public String getApplicableItemNames() {
        return applicableItemNames;
    }

    public boolean isUniquePossessionLimit() {
        return uniquePossessionLimit;
    }

    public String getEffect() {
        return effect;
    }

    public Member getReviewedBy() {
        return reviewedBy;
    }

    public Instant getReviewedAt() {
        return reviewedAt;
    }

    public String getDecisionNote() {
        return decisionNote;
    }

    public UUID getResultingPrefixEffectId() {
        return resultingPrefixEffectId;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    @PrePersist
    void prePersist() {
        Instant now = Instant.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    @PreUpdate
    void preUpdate() {
        this.updatedAt = Instant.now();
    }
}
