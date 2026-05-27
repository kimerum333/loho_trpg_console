package com.loho.trpgconsole.image.application;

import java.time.Instant;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class ImageCleanupScheduler {

    private final ImageAssetService imageAssetService;

    public ImageCleanupScheduler(ImageAssetService imageAssetService) {
        this.imageAssetService = imageAssetService;
    }

    @Scheduled(cron = "${loho.storage.orphan-cleanup-cron:0 0 0 * * *}")
    public void deleteExpiredOrphanImages() {
        imageAssetService.deleteExpiredOrphans(Instant.now());
    }
}
