package com.loho.trpgconsole.character.presentation;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import com.loho.trpgconsole.character.domain.CharacterGender;
import com.loho.trpgconsole.character.domain.CharacterSlotType;
import com.loho.trpgconsole.character.domain.CharacterStatus;
import com.loho.trpgconsole.character.domain.PlayerCharacter;

public record CharacterProfileResponse(
        UUID id,
        UUID ownerId,
        String ownerDisplayName,
        String nickname,
        String realName,
        int level,
        int epicLevel,
        int cr,
        CharacterGender gender,
        String genderName,
        String age,
        RaceResponse race,
        CharacterClassResponse characterClass,
        SubclassResponse subclass,
        CreedResponse creed,
        CustomCreedResponse customCreed,
        UUID portraitImageId,
        String fullPortraitUrl,
        String thumbnailPortraitUrl,
        List<String> customTags,
        String backstory,
        CharacterSlotType slotType,
        CharacterStatus status,
        String statusName,
        Instant submittedAt,
        Instant approvedAt,
        UUID approvedByMemberId,
        String approvedByDisplayName,
        Instant rejectedAt,
        UUID rejectedByMemberId,
        String rejectedByDisplayName,
        String rejectionReason,
        Instant deletionRequestedAt,
        Instant archivedAt,
        Instant createdAt,
        Instant updatedAt
) {

    public static CharacterProfileResponse from(PlayerCharacter character) {
        return new CharacterProfileResponse(
                character.getId(),
                character.getOwner().getId(),
                character.getOwner().getDisplayName(),
                character.getNickname(),
                character.getRealName(),
                character.getLevel(),
                character.getEpicLevel(),
                character.getCr(),
                character.getGender(),
                character.getGender().getDisplayName(),
                character.getAge(),
                RaceResponse.from(character.getRace()),
                CharacterClassResponse.from(character.getCharacterClass()),
                SubclassResponse.from(character.getSubclass()),
                CreedResponse.from(character.getCreed()),
                CustomCreedResponse.from(character),
                character.getPortraitImage() == null ? null : character.getPortraitImage().getId(),
                character.getFullPortraitUrl(),
                character.getThumbnailPortraitUrl(),
                character.getCustomTags().stream()
                        .map(tag -> tag.getName())
                        .toList(),
                character.getBackstory(),
                character.getSlotType(),
                character.getStatus(),
                character.getStatus().getDisplayName(),
                character.getSubmittedAt(),
                character.getApprovedAt(),
                character.getApprovedBy() == null ? null : character.getApprovedBy().getId(),
                character.getApprovedBy() == null ? null : character.getApprovedBy().getDisplayName(),
                character.getRejectedAt(),
                character.getRejectedBy() == null ? null : character.getRejectedBy().getId(),
                character.getRejectedBy() == null ? null : character.getRejectedBy().getDisplayName(),
                character.getRejectionReason(),
                character.getDeletionRequestedAt(),
                character.getArchivedAt(),
                character.getCreatedAt(),
                character.getUpdatedAt()
        );
    }
}
