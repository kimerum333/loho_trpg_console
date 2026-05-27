package com.loho.trpgconsole.character.domain;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.loho.trpgconsole.image.domain.ImageAsset;
import com.loho.trpgconsole.member.domain.Member;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "characters")
public class PlayerCharacter {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false)
    private Member owner;

    @Column(nullable = false, length = 50)
    private String nickname;

    @Column(nullable = false, length = 50)
    private String realName;

    @Column(nullable = false)
    private int level;

    @Column(nullable = false)
    private int epicLevel;

    @Column(nullable = false)
    private int cr;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private CharacterGender gender;

    @Column(nullable = false, length = 50)
    private String age;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "race_id", nullable = false)
    private Race race;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "character_class_id", nullable = false)
    private CharacterClass characterClass;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "subclass_id", nullable = false)
    private Subclass subclass;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "creed_id", nullable = false)
    private Creed creed;

    @Column(length = 50)
    private String customCreedName;

    @Column(length = 50)
    private String customCreedTag;

    @Column(length = 255)
    private String customCreedSummary;

    @Column(columnDefinition = "text")
    private String customCreedDescription;

    @Column(nullable = false, length = 2048)
    private String fullPortraitUrl;

    @Column(nullable = false, length = 2048)
    private String thumbnailPortraitUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "portrait_image_id")
    private ImageAsset portraitImage;

    @Column(nullable = false, columnDefinition = "text")
    private String backstory;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CharacterSlotType slotType;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private CharacterStatus status;

    @Column
    private Instant submittedAt;

    @Column
    private Instant approvedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "approved_by_member_id")
    private Member approvedBy;

    @Column
    private Instant rejectedAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "rejected_by_member_id")
    private Member rejectedBy;

    @Column(length = 1000)
    private String rejectionReason;

    @Column
    private Instant deletionRequestedAt;

    @Enumerated(EnumType.STRING)
    @Column(length = 30)
    private CharacterStatus statusBeforeDeletion;

    @Column
    private Instant archivedAt;

    @OneToMany(mappedBy = "character", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("displayOrder asc")
    private List<CharacterCustomTag> customTags = new ArrayList<>();

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected PlayerCharacter() {
    }

    private PlayerCharacter(Member owner) {
        this.id = UUID.randomUUID();
        this.owner = owner;
        this.slotType = CharacterSlotType.BASE;
        this.status = CharacterStatus.PROFILE_DRAFT;
    }

    public static PlayerCharacter createBase(
            Member owner,
            String nickname,
            String realName,
            int level,
            int epicLevel,
            int cr,
            CharacterGender gender,
            String age,
            Race race,
            CharacterClass characterClass,
            Subclass subclass,
            Creed creed,
            String customCreedName,
            String customCreedTag,
            String customCreedSummary,
            String customCreedDescription,
            ImageAsset portraitImage,
            String fullPortraitUrl,
            String thumbnailPortraitUrl,
            List<String> customTags,
            String backstory
    ) {
        PlayerCharacter character = new PlayerCharacter(owner);
        character.updateProfile(
                nickname,
                realName,
                level,
                epicLevel,
                cr,
                gender,
                age,
                race,
                characterClass,
                subclass,
                creed,
                customCreedName,
                customCreedTag,
                customCreedSummary,
                customCreedDescription,
                portraitImage,
                fullPortraitUrl,
                thumbnailPortraitUrl,
                customTags,
                backstory
        );
        return character;
    }

    public void updateProfile(
            String nickname,
            String realName,
            int level,
            int epicLevel,
            int cr,
            CharacterGender gender,
            String age,
            Race race,
            CharacterClass characterClass,
            Subclass subclass,
            Creed creed,
            String customCreedName,
            String customCreedTag,
            String customCreedSummary,
            String customCreedDescription,
            ImageAsset portraitImage,
            String fullPortraitUrl,
            String thumbnailPortraitUrl,
            List<String> customTags,
            String backstory
    ) {
        this.nickname = nickname;
        this.realName = realName;
        this.level = level;
        this.epicLevel = epicLevel;
        this.cr = cr;
        this.gender = gender;
        this.age = age;
        this.race = race;
        this.characterClass = characterClass;
        this.subclass = subclass;
        this.creed = creed;
        this.customCreedName = customCreedName;
        this.customCreedTag = customCreedTag;
        this.customCreedSummary = customCreedSummary;
        this.customCreedDescription = customCreedDescription;
        this.portraitImage = portraitImage;
        this.fullPortraitUrl = fullPortraitUrl;
        this.thumbnailPortraitUrl = thumbnailPortraitUrl;
        this.backstory = backstory;
        replaceCustomTags(customTags);

        if (this.status == CharacterStatus.PROFILE_REJECTED) {
            this.rejectedAt = null;
            this.rejectedBy = null;
            this.rejectionReason = null;
        }
    }

    public void submitProfile() {
        this.status = CharacterStatus.PROFILE_SUBMITTED;
        this.submittedAt = Instant.now();
    }

    public void approveProfile(Member approvedBy) {
        this.status = CharacterStatus.SHEET_DRAFT;
        this.approvedBy = approvedBy;
        this.approvedAt = Instant.now();
    }

    public void rejectProfile(Member rejectedBy, String reason) {
        this.status = CharacterStatus.PROFILE_REJECTED;
        this.rejectedBy = rejectedBy;
        this.rejectedAt = Instant.now();
        this.rejectionReason = reason;
    }

    public void archive() {
        this.status = CharacterStatus.ARCHIVED;
        this.archivedAt = Instant.now();
        this.deletionRequestedAt = null;
        this.statusBeforeDeletion = null;
    }

    public void requestDeletion() {
        this.statusBeforeDeletion = this.status;
        this.status = CharacterStatus.DELETE_PENDING;
        this.deletionRequestedAt = Instant.now();
    }

    public void restoreDeletion() {
        this.status = this.statusBeforeDeletion == null ? CharacterStatus.PROFILE_DRAFT : this.statusBeforeDeletion;
        this.statusBeforeDeletion = null;
        this.deletionRequestedAt = null;
    }

    public void detachPortrait() {
        this.portraitImage = null;
        this.fullPortraitUrl = "";
        this.thumbnailPortraitUrl = "";
    }

    private void replaceCustomTags(List<String> tags) {
        this.customTags.clear();
        for (int index = 0; index < tags.size(); index++) {
            this.customTags.add(new CharacterCustomTag(this, tags.get(index), index + 1));
        }
    }

    public UUID getId() {
        return id;
    }

    public Member getOwner() {
        return owner;
    }

    public String getNickname() {
        return nickname;
    }

    public String getRealName() {
        return realName;
    }

    public int getLevel() {
        return level;
    }

    public int getEpicLevel() {
        return epicLevel;
    }

    public int getCr() {
        return cr;
    }

    public CharacterGender getGender() {
        return gender;
    }

    public String getAge() {
        return age;
    }

    public Race getRace() {
        return race;
    }

    public CharacterClass getCharacterClass() {
        return characterClass;
    }

    public Subclass getSubclass() {
        return subclass;
    }

    public Creed getCreed() {
        return creed;
    }

    public String getCustomCreedName() {
        return customCreedName;
    }

    public String getCustomCreedTag() {
        return customCreedTag;
    }

    public String getCustomCreedSummary() {
        return customCreedSummary;
    }

    public String getCustomCreedDescription() {
        return customCreedDescription;
    }

    public String getFullPortraitUrl() {
        return fullPortraitUrl;
    }

    public String getThumbnailPortraitUrl() {
        return thumbnailPortraitUrl;
    }

    public ImageAsset getPortraitImage() {
        return portraitImage;
    }

    public String getBackstory() {
        return backstory;
    }

    public CharacterSlotType getSlotType() {
        return slotType;
    }

    public CharacterStatus getStatus() {
        return status;
    }

    public Instant getSubmittedAt() {
        return submittedAt;
    }

    public Instant getApprovedAt() {
        return approvedAt;
    }

    public Member getApprovedBy() {
        return approvedBy;
    }

    public Instant getRejectedAt() {
        return rejectedAt;
    }

    public Member getRejectedBy() {
        return rejectedBy;
    }

    public String getRejectionReason() {
        return rejectionReason;
    }

    public Instant getDeletionRequestedAt() {
        return deletionRequestedAt;
    }

    public CharacterStatus getStatusBeforeDeletion() {
        return statusBeforeDeletion;
    }

    public Instant getArchivedAt() {
        return archivedAt;
    }

    public List<CharacterCustomTag> getCustomTags() {
        return List.copyOf(customTags);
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
