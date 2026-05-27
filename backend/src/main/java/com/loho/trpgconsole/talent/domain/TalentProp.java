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
@Table(name = "talent_props")
public class TalentProp {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "talent_id", nullable = false)
    private Talent talent;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "prop_master_id")
    private Prop propMaster;

    @Column(nullable = false, length = 100)
    private String name;

    @Column
    private Integer pr;

    @Column(length = 100)
    private String prFormula;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TalentPropType propType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TalentPropAttribute attribute;

    @Column(nullable = false)
    private boolean destructible;

    @Column(nullable = false)
    private boolean trap;

    @Column
    private Integer disarmDifficulty;

    @Column
    private Integer analysisDifficulty;

    @Column(nullable = false, columnDefinition = "text")
    private String description;

    @Column(columnDefinition = "text")
    private String rawText;

    @Column(nullable = false)
    private int displayOrder;

    protected TalentProp() {
    }

    public TalentProp(
            Talent talent,
            Prop propMaster,
            String name,
            Integer pr,
            String prFormula,
            TalentPropType propType,
            TalentPropAttribute attribute,
            boolean destructible,
            boolean trap,
            Integer disarmDifficulty,
            Integer analysisDifficulty,
            String description,
            String rawText,
            int displayOrder
    ) {
        this.id = UUID.randomUUID();
        this.talent = talent;
        this.propMaster = propMaster;
        this.name = name;
        this.pr = pr;
        this.prFormula = prFormula;
        this.propType = propType;
        this.attribute = attribute;
        this.destructible = destructible;
        this.trap = trap;
        this.disarmDifficulty = disarmDifficulty;
        this.analysisDifficulty = analysisDifficulty;
        this.description = description;
        this.rawText = rawText;
        this.displayOrder = displayOrder;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public UUID getPropMasterId() {
        return propMaster == null ? null : propMaster.getId();
    }

    public String getPropMasterCode() {
        return propMaster == null ? null : propMaster.getCode();
    }

    public Integer getPr() {
        return pr;
    }

    public String getPrFormula() {
        return prFormula;
    }

    public TalentPropType getPropType() {
        return propType;
    }

    public TalentPropAttribute getAttribute() {
        return attribute;
    }

    public boolean isDestructible() {
        return destructible;
    }

    public boolean isTrap() {
        return trap;
    }

    public Integer getDisarmDifficulty() {
        return disarmDifficulty;
    }

    public Integer getAnalysisDifficulty() {
        return analysisDifficulty;
    }

    public String getDescription() {
        return description;
    }

    public String getRawText() {
        return rawText;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }
}
