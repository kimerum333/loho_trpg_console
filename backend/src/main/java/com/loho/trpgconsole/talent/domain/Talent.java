package com.loho.trpgconsole.talent.domain;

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
@Table(name = "talents")
public class Talent {

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 50)
    private String code;

    @Column(nullable = false, unique = true, length = 100)
    private String name;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TalentEntryType entryType;

    @Column(nullable = false)
    private int maxSr;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TalentTiming timing;

    @Column(length = 100)
    private String timingRaw;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TalentCheckType checkType;

    @Column(length = 100)
    private String checkRaw;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private TalentCheckStat myContestStat;

    @Column(length = 50)
    private String myCheckModifier;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private TalentCheckStat opponentContestStat;

    @Column(length = 50)
    private String opponentCheckModifier;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TalentRangeType rangeType;

    @Column(length = 100)
    private String rangeRaw;

    @Column
    private Integer rangeSquares;

    @Column(length = 50)
    private String rangeFormula;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TalentTargetType targetType;

    @Column(length = 100)
    private String targetRaw;

    @Column
    private Integer targetNumber;

    @Column(length = 50)
    private String targetFormula;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private TalentTargetSelection targetSelection;

    @Column(nullable = false)
    private int hateCost;

    @Column(nullable = false)
    private int fateCost;

    @Column(length = 255)
    private String costRaw;

    @Column(nullable = false)
    private boolean trainingTalent;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TalentKind talentKind;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TalentAttackType attackType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private TalentUsageLimitType usageLimitType;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private TalentUsageLimitFormula usageLimitFormula;

    @Column
    private Integer usageLimitNumber;

    @Column(length = 100)
    private String usageLimitRaw;

    @Column(nullable = false, columnDefinition = "text")
    private String description;

    @Column(nullable = false)
    private int displayOrder;

    @Column(nullable = false)
    private boolean active;

    @OneToMany(mappedBy = "talent", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TalentProp> props = new LinkedHashSet<>();

    @OneToMany(mappedBy = "talent", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TalentTag> tags = new LinkedHashSet<>();

    @OneToMany(mappedBy = "talent", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TalentAcquisitionRestriction> acquisitionRestrictions = new LinkedHashSet<>();

    @OneToMany(mappedBy = "sourceTalent", cascade = CascadeType.ALL, orphanRemoval = true)
    private Set<TalentGrantedExPower> grantedExPowers = new LinkedHashSet<>();

    protected Talent() {
    }

    private Talent(UUID id) {
        this.id = id;
    }

    public static Talent create(
            String code,
            String name,
            TalentEntryType entryType,
            int maxSr,
            TalentTiming timing,
            String timingRaw,
            TalentCheckType checkType,
            String checkRaw,
            TalentCheckStat myContestStat,
            String myCheckModifier,
            TalentCheckStat opponentContestStat,
            String opponentCheckModifier,
            TalentRangeType rangeType,
            String rangeRaw,
            Integer rangeSquares,
            String rangeFormula,
            TalentTargetType targetType,
            String targetRaw,
            Integer targetNumber,
            String targetFormula,
            TalentTargetSelection targetSelection,
            int hateCost,
            int fateCost,
            String costRaw,
            boolean trainingTalent,
            TalentKind talentKind,
            TalentAttackType attackType,
            TalentUsageLimitType usageLimitType,
            TalentUsageLimitFormula usageLimitFormula,
            Integer usageLimitNumber,
            String usageLimitRaw,
            String description,
            int displayOrder,
            boolean active
    ) {
        Talent talent = new Talent(UUID.randomUUID());
        talent.update(
                code,
                name,
                entryType,
                maxSr,
                timing,
                timingRaw,
                checkType,
                checkRaw,
                myContestStat,
                myCheckModifier,
                opponentContestStat,
                opponentCheckModifier,
                rangeType,
                rangeRaw,
                rangeSquares,
                rangeFormula,
                targetType,
                targetRaw,
                targetNumber,
                targetFormula,
                targetSelection,
                hateCost,
                fateCost,
                costRaw,
                trainingTalent,
                talentKind,
                attackType,
                usageLimitType,
                usageLimitFormula,
                usageLimitNumber,
                usageLimitRaw,
                description,
                displayOrder,
                active
        );
        return talent;
    }

    public void update(
            String code,
            String name,
            TalentEntryType entryType,
            int maxSr,
            TalentTiming timing,
            String timingRaw,
            TalentCheckType checkType,
            String checkRaw,
            TalentCheckStat myContestStat,
            String myCheckModifier,
            TalentCheckStat opponentContestStat,
            String opponentCheckModifier,
            TalentRangeType rangeType,
            String rangeRaw,
            Integer rangeSquares,
            String rangeFormula,
            TalentTargetType targetType,
            String targetRaw,
            Integer targetNumber,
            String targetFormula,
            TalentTargetSelection targetSelection,
            int hateCost,
            int fateCost,
            String costRaw,
            boolean trainingTalent,
            TalentKind talentKind,
            TalentAttackType attackType,
            TalentUsageLimitType usageLimitType,
            TalentUsageLimitFormula usageLimitFormula,
            Integer usageLimitNumber,
            String usageLimitRaw,
            String description,
            int displayOrder,
            boolean active
    ) {
        this.code = code;
        this.name = name;
        this.entryType = entryType;
        this.maxSr = maxSr;
        this.timing = timing;
        this.timingRaw = timingRaw;
        this.checkType = checkType;
        this.checkRaw = checkRaw;
        this.myContestStat = myContestStat;
        this.myCheckModifier = myCheckModifier;
        this.opponentContestStat = opponentContestStat;
        this.opponentCheckModifier = opponentCheckModifier;
        this.rangeType = rangeType;
        this.rangeRaw = rangeRaw;
        this.rangeSquares = rangeSquares;
        this.rangeFormula = rangeFormula;
        this.targetType = targetType;
        this.targetRaw = targetRaw;
        this.targetNumber = targetNumber;
        this.targetFormula = targetFormula;
        this.targetSelection = targetSelection;
        this.hateCost = hateCost;
        this.fateCost = fateCost;
        this.costRaw = costRaw;
        this.trainingTalent = trainingTalent;
        this.talentKind = talentKind;
        this.attackType = attackType;
        this.usageLimitType = usageLimitType;
        this.usageLimitFormula = usageLimitFormula;
        this.usageLimitNumber = usageLimitNumber;
        this.usageLimitRaw = usageLimitRaw;
        this.description = description;
        this.displayOrder = displayOrder;
        this.active = active;
    }

    public void replaceProps(List<TalentProp> nextProps) {
        this.props.clear();
        this.props.addAll(nextProps);
    }

    public void replaceTags(List<String> nextTags) {
        Map<String, TalentTag> currentByName = this.tags.stream()
                .collect(
                        LinkedHashMap::new,
                        (map, tag) -> map.put(tag.getName(), tag),
                        LinkedHashMap::putAll
                );
        Set<String> nextNames = new LinkedHashSet<>(nextTags);
        this.tags.removeIf(tag -> !nextNames.contains(tag.getName()));
        for (int index = 0; index < nextTags.size(); index++) {
            String name = nextTags.get(index);
            TalentTag existing = currentByName.get(name);
            if (existing == null) {
                this.tags.add(new TalentTag(this, name, index + 1));
            } else {
                existing.changeDisplayOrder(index + 1);
            }
        }
    }

    public void replaceAcquisitionRestrictions(List<TalentAcquisitionRestriction> nextRestrictions) {
        this.acquisitionRestrictions.clear();
        this.acquisitionRestrictions.addAll(nextRestrictions);
    }

    public void replaceGrantedExPowers(List<Talent> exPowers) {
        Map<UUID, TalentGrantedExPower> currentByExPowerId = this.grantedExPowers.stream()
                .collect(
                        LinkedHashMap::new,
                        (map, grantedExPower) -> map.put(grantedExPower.getExPower().getId(), grantedExPower),
                        LinkedHashMap::putAll
                );
        Set<UUID> nextIds = exPowers.stream()
                .map(Talent::getId)
                .collect(LinkedHashSet::new, LinkedHashSet::add, LinkedHashSet::addAll);
        this.grantedExPowers.removeIf(grantedExPower -> !nextIds.contains(grantedExPower.getExPower().getId()));
        for (int index = 0; index < exPowers.size(); index++) {
            Talent exPower = exPowers.get(index);
            TalentGrantedExPower existing = currentByExPowerId.get(exPower.getId());
            if (existing == null) {
                this.grantedExPowers.add(new TalentGrantedExPower(this, exPower, index + 1));
            } else {
                existing.changeDisplayOrder(index + 1);
            }
        }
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

    public TalentEntryType getEntryType() {
        return entryType;
    }

    public int getMaxSr() {
        return maxSr;
    }

    public TalentTiming getTiming() {
        return timing;
    }

    public String getTimingRaw() {
        return timingRaw;
    }

    public TalentCheckType getCheckType() {
        return checkType;
    }

    public String getCheckRaw() {
        return checkRaw;
    }

    public TalentCheckStat getMyContestStat() {
        return myContestStat;
    }

    public String getMyCheckModifier() {
        return myCheckModifier;
    }

    public TalentCheckStat getOpponentContestStat() {
        return opponentContestStat;
    }

    public String getOpponentCheckModifier() {
        return opponentCheckModifier;
    }

    public TalentRangeType getRangeType() {
        return rangeType;
    }

    public String getRangeRaw() {
        return rangeRaw;
    }

    public Integer getRangeSquares() {
        return rangeSquares;
    }

    public String getRangeFormula() {
        return rangeFormula;
    }

    public TalentTargetType getTargetType() {
        return targetType;
    }

    public String getTargetRaw() {
        return targetRaw;
    }

    public Integer getTargetNumber() {
        return targetNumber;
    }

    public String getTargetFormula() {
        return targetFormula;
    }

    public TalentTargetSelection getTargetSelection() {
        return targetSelection;
    }

    public int getHateCost() {
        return hateCost;
    }

    public int getFateCost() {
        return fateCost;
    }

    public String getCostRaw() {
        return costRaw;
    }

    public boolean isTrainingTalent() {
        return trainingTalent;
    }

    public TalentKind getTalentKind() {
        return talentKind;
    }

    public TalentAttackType getAttackType() {
        return attackType;
    }

    public TalentUsageLimitType getUsageLimitType() {
        return usageLimitType;
    }

    public TalentUsageLimitFormula getUsageLimitFormula() {
        return usageLimitFormula;
    }

    public Integer getUsageLimitNumber() {
        return usageLimitNumber;
    }

    public String getUsageLimitRaw() {
        return usageLimitRaw;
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

    public List<TalentProp> getProps() {
        return props.stream()
                .sorted(Comparator.comparingInt(TalentProp::getDisplayOrder))
                .toList();
    }

    public List<TalentTag> getTags() {
        return tags.stream()
                .sorted(Comparator.comparingInt(TalentTag::getDisplayOrder))
                .toList();
    }

    public List<TalentAcquisitionRestriction> getAcquisitionRestrictions() {
        return acquisitionRestrictions.stream()
                .sorted(Comparator.comparingInt(TalentAcquisitionRestriction::getDisplayOrder))
                .toList();
    }

    public List<TalentGrantedExPower> getGrantedExPowers() {
        return grantedExPowers.stream()
                .sorted(Comparator.comparingInt(TalentGrantedExPower::getDisplayOrder))
                .toList();
    }
}
