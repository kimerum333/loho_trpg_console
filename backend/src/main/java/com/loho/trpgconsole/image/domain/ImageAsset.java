package com.loho.trpgconsole.image.domain;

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
@Table(name = "image_assets")
public class ImageAsset {

    @Id
    private UUID id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "uploader_id", nullable = false)
    private Member uploader;

    @Column(nullable = false, length = 255)
    private String originalFilename;

    @Column(nullable = false, unique = true, length = 255)
    private String storedFilename;

    @Column(nullable = false, length = 100)
    private String contentType;

    @Column(nullable = false)
    private long sizeBytes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private ImageAssetStatus status;

    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    @Column
    private Instant connectedAt;

    protected ImageAsset() {
    }

    private ImageAsset(
            UUID id,
            Member uploader,
            String originalFilename,
            String storedFilename,
            String contentType,
            long sizeBytes
    ) {
        this.id = id;
        this.uploader = uploader;
        this.originalFilename = originalFilename;
        this.storedFilename = storedFilename;
        this.contentType = contentType;
        this.sizeBytes = sizeBytes;
        this.status = ImageAssetStatus.ORPHAN;
    }

    public static ImageAsset createOrphan(
            UUID id,
            Member uploader,
            String originalFilename,
            String storedFilename,
            String contentType,
            long sizeBytes
    ) {
        return new ImageAsset(id, uploader, originalFilename, storedFilename, contentType, sizeBytes);
    }

    public void connect() {
        this.status = ImageAssetStatus.CONNECTED;
        if (this.connectedAt == null) {
            this.connectedAt = Instant.now();
        }
    }

    public void disconnect() {
        this.status = ImageAssetStatus.ORPHAN;
        this.connectedAt = null;
    }

    public UUID getId() {
        return id;
    }

    public Member getUploader() {
        return uploader;
    }

    public String getOriginalFilename() {
        return originalFilename;
    }

    public String getStoredFilename() {
        return storedFilename;
    }

    public String getContentType() {
        return contentType;
    }

    public long getSizeBytes() {
        return sizeBytes;
    }

    public ImageAssetStatus getStatus() {
        return status;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getConnectedAt() {
        return connectedAt;
    }

    @PrePersist
    void prePersist() {
        this.createdAt = Instant.now();
    }
}
