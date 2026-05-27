package com.loho.trpgconsole.item.domain;

import java.util.UUID;

import com.loho.trpgconsole.member.domain.Member;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "prefix_effects")
public class PrefixEffect {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, unique = true, length = 100)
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

    @Column(length = 255)
    private String sourceFile;

    @Column
    private Integer sourceRecordNumber;

    @Column(nullable = false)
    private int displayOrder;

    @Column(nullable = false)
    private boolean active;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "submitted_by_member_id")
    private Member submittedBy;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by_member_id")
    private Member approvedBy;

    protected PrefixEffect() {
    }

    private PrefixEffect(UUID id) {
        this.id = id;
    }

    public static PrefixEffect create(
            String code,
            String name,
            int magicGrade,
            boolean repeatable,
            String applicableRaw,
            String exclusiveRequirementRaw,
            String applicableItemNames,
            boolean uniquePossessionLimit,
            String effect,
            String sourceFile,
            Integer sourceRecordNumber,
            int displayOrder,
            boolean active
    ) {
        PrefixEffect prefixEffect = new PrefixEffect(UUID.randomUUID());
        prefixEffect.update(
                code,
                name,
                magicGrade,
                repeatable,
                applicableRaw,
                exclusiveRequirementRaw,
                applicableItemNames,
                uniquePossessionLimit,
                effect,
                sourceFile,
                sourceRecordNumber,
                displayOrder,
                active
        );
        return prefixEffect;
    }

    public void update(
            String code,
            String name,
            int magicGrade,
            boolean repeatable,
            String applicableRaw,
            String exclusiveRequirementRaw,
            String applicableItemNames,
            boolean uniquePossessionLimit,
            String effect,
            String sourceFile,
            Integer sourceRecordNumber,
            int displayOrder,
            boolean active
    ) {
        this.code = code;
        this.name = name;
        this.magicGrade = magicGrade;
        this.repeatable = repeatable;
        this.applicableRaw = applicableRaw;
        this.exclusiveRequirementRaw = exclusiveRequirementRaw;
        this.applicableItemNames = applicableItemNames;
        this.uniquePossessionLimit = uniquePossessionLimit;
        this.effect = effect;
        this.sourceFile = sourceFile;
        this.sourceRecordNumber = sourceRecordNumber;
        this.displayOrder = displayOrder;
        this.active = active;
    }

    public void deactivate() {
        this.active = false;
    }

    public void assignProvenance(Member submittedBy, Member approvedBy) {
        this.submittedBy = submittedBy;
        this.approvedBy = approvedBy;
    }

    public UUID getId() {
        return id;
    }

    public String getCode() {
        return code;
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

    public String getSourceFile() {
        return sourceFile;
    }

    public Integer getSourceRecordNumber() {
        return sourceRecordNumber;
    }

    public Member getSubmittedBy() {
        return submittedBy;
    }

    public Member getApprovedBy() {
        return approvedBy;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public boolean isActive() {
        return active;
    }
}
