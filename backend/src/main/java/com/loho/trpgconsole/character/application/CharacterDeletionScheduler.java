package com.loho.trpgconsole.character.application;

import java.time.Instant;

import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
public class CharacterDeletionScheduler {

    private final CharacterProfileService characterProfileService;

    public CharacterDeletionScheduler(CharacterProfileService characterProfileService) {
        this.characterProfileService = characterProfileService;
    }

    @Scheduled(cron = "${loho.character.deletion-cleanup-cron:0 0 0 * * *}")
    public void archiveExpiredDeletionPendingProfiles() {
        characterProfileService.archiveExpiredDeletionPendingProfiles(Instant.now());
    }
}
