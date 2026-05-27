package com.loho.trpgconsole.member.domain;

import java.time.Instant;
import java.util.Locale;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "members")
public class Member {

    public static final int DEFAULT_CHARACTER_SLOT_LIMIT = 4;

    @Id
    private UUID id;

    @Column(nullable = false, unique = true, length = 255)
    private String email;

    @Column(nullable = false, length = 50)
    private String displayName;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MemberRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private MemberStatus status;

    @Column(nullable = false)
    private int characterSlotLimit;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column(nullable = false)
    private Instant updatedAt;

    protected Member() {
    }

    private Member(UUID id, String email, String displayName, MemberRole role, MemberStatus status, int characterSlotLimit) {
        this.id = id;
        this.email = normalizeEmail(email);
        this.displayName = displayName;
        this.role = role;
        this.status = status;
        this.characterSlotLimit = characterSlotLimit;
    }

    public static Member createPlayer(String email, String displayName) {
        return new Member(
                UUID.randomUUID(),
                email,
                displayName,
                MemberRole.PLAYER,
                MemberStatus.ACTIVE,
                DEFAULT_CHARACTER_SLOT_LIMIT
        );
    }

    public void changeStatus(MemberStatus status) {
        this.status = status;
    }

    public void changeRole(MemberRole role) {
        this.role = role;
    }

    public void openCharacterSlots(int additionalSlots) {
        if (additionalSlots <= 0) {
            throw new IllegalArgumentException("additionalSlots must be positive");
        }
        this.characterSlotLimit += additionalSlots;
    }

    public UUID getId() {
        return id;
    }

    public String getEmail() {
        return email;
    }

    public String getDisplayName() {
        return displayName;
    }

    public MemberRole getRole() {
        return role;
    }

    public MemberStatus getStatus() {
        return status;
    }

    public int getCharacterSlotLimit() {
        return characterSlotLimit;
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

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}

