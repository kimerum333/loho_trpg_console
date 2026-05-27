package com.loho.trpgconsole.talent.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "talent_acquisition_restrictions")
public class TalentAcquisitionRestriction {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "talent_id", nullable = false)
    private Talent talent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TalentAcquisitionRestrictionType restrictionType;

    @Column(length = 100)
    private String referenceCode;

    @Column(nullable = false, length = 100)
    private String displayText;

    @Column(nullable = false, length = 255)
    private String rawText;

    @Column(nullable = false)
    private int displayOrder;

    protected TalentAcquisitionRestriction() {
    }

    public TalentAcquisitionRestriction(
            Talent talent,
            TalentAcquisitionRestrictionType restrictionType,
            String referenceCode,
            String displayText,
            String rawText,
            int displayOrder
    ) {
        this.id = UUID.randomUUID();
        this.talent = talent;
        this.restrictionType = restrictionType;
        this.referenceCode = referenceCode;
        this.displayText = displayText;
        this.rawText = rawText;
        this.displayOrder = displayOrder;
    }

    public UUID getId() {
        return id;
    }

    public TalentAcquisitionRestrictionType getRestrictionType() {
        return restrictionType;
    }

    public String getReferenceCode() {
        return referenceCode;
    }

    public String getDisplayText() {
        return displayText;
    }

    public String getRawText() {
        return rawText;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }
}
