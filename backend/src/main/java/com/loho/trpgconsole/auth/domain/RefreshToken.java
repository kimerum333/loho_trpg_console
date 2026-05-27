package com.loho.trpgconsole.auth.domain;

import java.time.Instant;
import java.util.UUID;

import com.loho.trpgconsole.member.domain.Member;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.Table;

@Entity
@Table(name = "refresh_tokens")
public class RefreshToken {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(nullable = false, unique = true, length = 64)
    private String tokenHash;

    @Column(nullable = false)
    private UUID familyId;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private RefreshTokenStatus status;

    @Column(nullable = false)
    private Instant expiresAt;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column
    private Instant usedAt;

    @Column
    private UUID rotatedToTokenId;

    protected RefreshToken() {
    }

    private RefreshToken(UUID id, Member member, String tokenHash, UUID familyId, Instant expiresAt) {
        this.id = id;
        this.member = member;
        this.tokenHash = tokenHash;
        this.familyId = familyId;
        this.status = RefreshTokenStatus.ACTIVE;
        this.expiresAt = expiresAt;
    }

    public static RefreshToken issue(Member member, String tokenHash, UUID familyId, Instant expiresAt) {
        return new RefreshToken(UUID.randomUUID(), member, tokenHash, familyId, expiresAt);
    }

    public void rotateTo(UUID rotatedToTokenId) {
        this.status = RefreshTokenStatus.ROTATED;
        this.usedAt = Instant.now();
        this.rotatedToTokenId = rotatedToTokenId;
    }

    public void revoke() {
        this.status = RefreshTokenStatus.REVOKED;
        this.usedAt = Instant.now();
    }

    public boolean isActiveAt(Instant now) {
        return status == RefreshTokenStatus.ACTIVE && expiresAt.isAfter(now);
    }

    public UUID getId() {
        return id;
    }

    public Member getMember() {
        return member;
    }

    public UUID getFamilyId() {
        return familyId;
    }

    public RefreshTokenStatus getStatus() {
        return status;
    }

    @PrePersist
    void prePersist() {
        this.createdAt = Instant.now();
    }
}

