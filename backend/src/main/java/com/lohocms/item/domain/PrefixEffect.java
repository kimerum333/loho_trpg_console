package com.lohocms.item.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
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

    @Column(nullable = false, columnDefinition = "text")
    private String effect;

    @Column(nullable = false, length = 255)
    private String sourceFile;

    @Column(nullable = false)
    private int sourceRecordNumber;

    @Column(nullable = false)
    private int displayOrder;

    @Column(nullable = false)
    private boolean active;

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
            String effect,
            String sourceFile,
            int sourceRecordNumber,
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
            String effect,
            String sourceFile,
            int sourceRecordNumber,
            int displayOrder,
            boolean active
    ) {
        this.code = code;
        this.name = name;
        this.magicGrade = magicGrade;
        this.repeatable = repeatable;
        this.applicableRaw = applicableRaw;
        this.effect = effect;
        this.sourceFile = sourceFile;
        this.sourceRecordNumber = sourceRecordNumber;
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

    public int getMagicGrade() {
        return magicGrade;
    }

    public boolean isRepeatable() {
        return repeatable;
    }

    public String getApplicableRaw() {
        return applicableRaw;
    }

    public String getEffect() {
        return effect;
    }

    public String getSourceFile() {
        return sourceFile;
    }

    public int getSourceRecordNumber() {
        return sourceRecordNumber;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public boolean isActive() {
        return active;
    }
}
