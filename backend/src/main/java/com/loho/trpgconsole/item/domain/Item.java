package com.loho.trpgconsole.item.domain;

import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;

@Entity
@Table(name = "items")
public class Item {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, unique = true, length = 150)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(name = "item_category", nullable = false, length = 30)
    private ItemCategory category;

    @Column(length = 100)
    private String categoryRaw;

    @Column(nullable = false)
    private int rank;

    @Column
    private Integer magicGrade;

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

    @Column
    private Integer price;

    @Column(length = 50)
    private String priceRaw;

    @Column(nullable = false, columnDefinition = "text")
    private String effect;

    @Column(columnDefinition = "text")
    private String flavorText;

    @Column(length = 150)
    private String eventName;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private ItemEquipmentPosition equipmentPosition;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private ItemWeaponType weaponType;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private ItemWeaponAttackType weaponAttackType;

    @Column(nullable = false)
    private boolean lightweight;

    @Column(nullable = false)
    private boolean shield;

    @Column(nullable = false)
    private boolean instrument;

    @Column(nullable = false)
    private boolean notForSale;

    @Column(nullable = false)
    private boolean tradeLocked;

    @Column
    private Integer attackPower;

    @Column
    private Integer extraAttackPower;

    @Column
    private Integer hitModifier;

    @Column
    private Integer physicalDefense;

    @Column
    private Integer magicalDefense;

    @Column
    private Integer magicPower;

    @Column
    private Integer extraMagicPower;

    @Column
    private Integer actionModifier;

    @Column(nullable = false, length = 255)
    private String sourceFile;

    @Column(nullable = false)
    private int sourceRecordNumber;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private ItemSourceRowKind sourceRowKind;

    @Column(nullable = false)
    private int displayOrder;

    @Column(nullable = false)
    private boolean active;

    @OneToMany(mappedBy = "item", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ItemTag> tags = new LinkedHashSet<>();

    @OneToMany(mappedBy = "item", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<ItemRelatedPower> relatedPowers = new LinkedHashSet<>();

    protected Item() {
    }

    private Item(UUID id) {
        this.id = id;
    }

    public static Item create(
            String code,
            String name,
            ItemCategory category,
            String categoryRaw,
            int rank,
            Integer magicGrade,
            String timingRaw,
            String targetRaw,
            String rangeRaw,
            String checkRaw,
            String costRaw,
            Integer price,
            String priceRaw,
            String effect,
            String flavorText,
            String eventName,
            ItemEquipmentPosition equipmentPosition,
            ItemWeaponType weaponType,
            ItemWeaponAttackType weaponAttackType,
            boolean lightweight,
            boolean shield,
            boolean instrument,
            boolean notForSale,
            boolean tradeLocked,
            Integer attackPower,
            Integer extraAttackPower,
            Integer hitModifier,
            Integer physicalDefense,
            Integer magicalDefense,
            Integer magicPower,
            Integer extraMagicPower,
            Integer actionModifier,
            String sourceFile,
            int sourceRecordNumber,
            ItemSourceRowKind sourceRowKind,
            int displayOrder,
            boolean active
    ) {
        Item item = new Item(UUID.randomUUID());
        item.update(
                code,
                name,
                category,
                categoryRaw,
                rank,
                magicGrade,
                timingRaw,
                targetRaw,
                rangeRaw,
                checkRaw,
                costRaw,
                price,
                priceRaw,
                effect,
                flavorText,
                eventName,
                equipmentPosition,
                weaponType,
                weaponAttackType,
                lightweight,
                shield,
                instrument,
                notForSale,
                tradeLocked,
                attackPower,
                extraAttackPower,
                hitModifier,
                physicalDefense,
                magicalDefense,
                magicPower,
                extraMagicPower,
                actionModifier,
                sourceFile,
                sourceRecordNumber,
                sourceRowKind,
                displayOrder,
                active
        );
        return item;
    }

    public void update(
            String code,
            String name,
            ItemCategory category,
            String categoryRaw,
            int rank,
            Integer magicGrade,
            String timingRaw,
            String targetRaw,
            String rangeRaw,
            String checkRaw,
            String costRaw,
            Integer price,
            String priceRaw,
            String effect,
            String flavorText,
            String eventName,
            ItemEquipmentPosition equipmentPosition,
            ItemWeaponType weaponType,
            ItemWeaponAttackType weaponAttackType,
            boolean lightweight,
            boolean shield,
            boolean instrument,
            boolean notForSale,
            boolean tradeLocked,
            Integer attackPower,
            Integer extraAttackPower,
            Integer hitModifier,
            Integer physicalDefense,
            Integer magicalDefense,
            Integer magicPower,
            Integer extraMagicPower,
            Integer actionModifier,
            String sourceFile,
            int sourceRecordNumber,
            ItemSourceRowKind sourceRowKind,
            int displayOrder,
            boolean active
    ) {
        this.code = code;
        this.name = name;
        this.category = category;
        this.categoryRaw = categoryRaw;
        this.rank = rank;
        this.magicGrade = magicGrade;
        this.timingRaw = timingRaw;
        this.targetRaw = targetRaw;
        this.rangeRaw = rangeRaw;
        this.checkRaw = checkRaw;
        this.costRaw = costRaw;
        this.price = price;
        this.priceRaw = priceRaw;
        this.effect = effect;
        this.flavorText = flavorText;
        this.eventName = eventName;
        this.equipmentPosition = equipmentPosition;
        this.weaponType = weaponType;
        this.weaponAttackType = weaponAttackType;
        this.lightweight = lightweight;
        this.shield = shield;
        this.instrument = instrument;
        this.notForSale = notForSale;
        this.tradeLocked = tradeLocked;
        this.attackPower = attackPower;
        this.extraAttackPower = extraAttackPower;
        this.hitModifier = hitModifier;
        this.physicalDefense = physicalDefense;
        this.magicalDefense = magicalDefense;
        this.magicPower = magicPower;
        this.extraMagicPower = extraMagicPower;
        this.actionModifier = actionModifier;
        this.sourceFile = sourceFile;
        this.sourceRecordNumber = sourceRecordNumber;
        this.sourceRowKind = sourceRowKind;
        this.displayOrder = displayOrder;
        this.active = active;
    }

    public void replaceTags(List<String> nextTags) {
        Map<String, ItemTag> currentByName = this.tags.stream()
                .collect(
                        LinkedHashMap::new,
                        (map, tag) -> map.put(tag.getName(), tag),
                        LinkedHashMap::putAll
                );
        Set<String> nextNames = new LinkedHashSet<>(nextTags);
        this.tags.removeIf(tag -> !nextNames.contains(tag.getName()));
        for (int index = 0; index < nextTags.size(); index++) {
            String name = nextTags.get(index);
            ItemTag existing = currentByName.get(name);
            if (existing == null) {
                this.tags.add(new ItemTag(this, name, index + 1));
            } else {
                existing.changeDisplayOrder(index + 1);
            }
        }
    }

    public void replaceRelatedPowers(List<ItemRelatedPower> nextPowers) {
        this.relatedPowers.clear();
        this.relatedPowers.addAll(nextPowers);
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

    public ItemCategory getCategory() {
        return category;
    }

    public String getCategoryRaw() {
        return categoryRaw;
    }

    public int getRank() {
        return rank;
    }

    public Integer getMagicGrade() {
        return magicGrade;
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

    public Integer getPrice() {
        return price;
    }

    public String getPriceRaw() {
        return priceRaw;
    }

    public String getEffect() {
        return effect;
    }

    public String getFlavorText() {
        return flavorText;
    }

    public String getEventName() {
        return eventName;
    }

    public ItemEquipmentPosition getEquipmentPosition() {
        return equipmentPosition;
    }

    public ItemWeaponType getWeaponType() {
        return weaponType;
    }

    public ItemWeaponAttackType getWeaponAttackType() {
        return weaponAttackType;
    }

    public boolean isLightweight() {
        return lightweight;
    }

    public boolean isShield() {
        return shield;
    }

    public boolean isInstrument() {
        return instrument;
    }

    public boolean isNotForSale() {
        return notForSale;
    }

    public boolean isTradeLocked() {
        return tradeLocked;
    }

    public Integer getAttackPower() {
        return attackPower;
    }

    public Integer getExtraAttackPower() {
        return extraAttackPower;
    }

    public Integer getHitModifier() {
        return hitModifier;
    }

    public Integer getPhysicalDefense() {
        return physicalDefense;
    }

    public Integer getMagicalDefense() {
        return magicalDefense;
    }

    public Integer getMagicPower() {
        return magicPower;
    }

    public Integer getExtraMagicPower() {
        return extraMagicPower;
    }

    public Integer getActionModifier() {
        return actionModifier;
    }

    public String getSourceFile() {
        return sourceFile;
    }

    public int getSourceRecordNumber() {
        return sourceRecordNumber;
    }

    public ItemSourceRowKind getSourceRowKind() {
        return sourceRowKind;
    }

    public int getDisplayOrder() {
        return displayOrder;
    }

    public boolean isActive() {
        return active;
    }

    public List<ItemTag> getTags() {
        return tags.stream()
                .sorted(Comparator.comparingInt(ItemTag::getDisplayOrder))
                .toList();
    }

    public List<ItemRelatedPower> getRelatedPowers() {
        return relatedPowers.stream()
                .sorted(Comparator.comparingInt(ItemRelatedPower::getDisplayOrder))
                .toList();
    }
}
