package com.lohocms.image.presentation;

import java.time.Instant;
import java.util.UUID;

import com.lohocms.image.application.ImageAssetService;
import com.lohocms.image.domain.ImageAsset;
import com.lohocms.image.domain.ImageAssetStatus;

public record ImageAssetResponse(
        UUID id,
        String url,
        String originalFilename,
        String contentType,
        long sizeBytes,
        ImageAssetStatus status,
        Instant createdAt
) {

    public static ImageAssetResponse from(ImageAsset image, ImageAssetService imageAssetService) {
        return new ImageAssetResponse(
                image.getId(),
                imageAssetService.publicUrl(image),
                image.getOriginalFilename(),
                image.getContentType(),
                image.getSizeBytes(),
                image.getStatus(),
                image.getCreatedAt()
        );
    }
}
