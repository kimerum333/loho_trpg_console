package com.loho.trpgconsole.item.domain;

import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "item_related_powers")
public class ItemRelatedPower {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "item_id", nullable = false)
    private Item item;

    @Column(nullable = false, length = 150)
    private String name;

    @Column(length = 100)
    private String timingRaw;

    @Column(length = 100)
    private String targetRaw;

    @Column(length = 100)
    private String rangeRaw;

    @Column(length = 100)
    private String checkRaw;

    @Column(length = 100)
    private String costRaw;

    @Column(length = 255)
    private String tagsRaw;

    @Column(nullable = false, columnDefinition = "text")
    private String effect;

    @Column(nullable = false)
    private int displayOrder;

    protected ItemRelatedPower() {
    }

    public ItemRelatedPower(
            Item item,
            String name,
            String timingRaw,
            String targetRaw,
            String rangeRaw,
            String checkRaw,
            String costRaw,
            String tagsRaw,
            String effect,
            int displayOrder
    ) {
        this.id = UUID.randomUUID();
        this.item = item;
        this.name = name;
        this.timingRaw = timingRaw;
        this.targetRaw = targetRaw;
        this.rangeRaw = rangeRaw;
        this.checkRaw = checkRaw;
        this.costRaw = costRaw;
        this.tagsRaw = tagsRaw;
        this.effect = effect;
        this.displayOrder = displayOrder;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getTimingRaw() {
        return timingRaw;
    }

    public String getTargetRaw() {
        return targetRaw;
    }

    public String getRangeRaw() {
        return rangeRaw;
    }

    public String getCheckRaw() {
        return checkRaw;
    }

    public String getCostRaw() {
        return costRaw;
    }

    public String getTagsRaw() {
        return tagsRaw;
    }

    public String getEffect() {
        return effect;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }
}
