package com.loho.trpgconsole.talent.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "props")
public class Prop {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Column
    private Integer defaultPr;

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

    @Column(nullable = false)
    private int displayOrder;

    @Column(nullable = false)
    private boolean active;

    protected Prop() {
    }

    private Prop(UUID id) {
        this.id = id;
    }

    public static Prop create(
            String code,
            String name,
            Integer defaultPr,
            TalentPropType propType,
            TalentPropAttribute attribute,
            boolean destructible,
            boolean trap,
            Integer disarmDifficulty,
            Integer analysisDifficulty,
            String description,
            int displayOrder,
            boolean active
    ) {
        Prop prop = new Prop(UUID.randomUUID());
        prop.update(
                code,
                name,
                defaultPr,
                propType,
                attribute,
                destructible,
                trap,
                disarmDifficulty,
                analysisDifficulty,
                description,
                displayOrder,
                active
        );
        return prop;
    }

    public void update(
            String code,
            String name,
            Integer defaultPr,
            TalentPropType propType,
            TalentPropAttribute attribute,
            boolean destructible,
            boolean trap,
            Integer disarmDifficulty,
            Integer analysisDifficulty,
            String description,
            int displayOrder,
            boolean active
    ) {
        this.code = code;
        this.name = name;
        this.defaultPr = defaultPr;
        this.propType = propType;
        this.attribute = attribute;
        this.destructible = destructible;
        this.trap = trap;
        this.disarmDifficulty = disarmDifficulty;
        this.analysisDifficulty = analysisDifficulty;
        this.description = description;
        this.displayOrder = displayOrder;
        this.active = active;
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

    public Integer getDefaultPr() {
        return defaultPr;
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

    public int getDisplayOrder() {
        return displayOrder;
    }

    public boolean isActive() {
        return active;
    }
}
