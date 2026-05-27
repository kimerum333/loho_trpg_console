package com.loho.trpgconsole.character.application;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.loho.trpgconsole.character.domain.CharacterClass;
import com.loho.trpgconsole.character.domain.CharacterClassRepository;
import com.loho.trpgconsole.character.domain.CharacterStatus;
import com.loho.trpgconsole.character.domain.Creed;
import com.loho.trpgconsole.character.domain.CreedRepository;
import com.loho.trpgconsole.character.domain.PlayerCharacter;
import com.loho.trpgconsole.character.domain.PlayerCharacterRepository;
import com.loho.trpgconsole.character.domain.Race;
import com.loho.trpgconsole.character.domain.RaceRepository;
import com.loho.trpgconsole.character.domain.Subclass;
import com.loho.trpgconsole.character.domain.SubclassRepository;
import com.loho.trpgconsole.common.exception.BusinessRuleViolationException;
import com.loho.trpgconsole.common.exception.DuplicateResourceException;
import com.loho.trpgconsole.common.exception.ForbiddenException;
import com.loho.trpgconsole.common.exception.NotFoundException;
import com.loho.trpgconsole.common.exception.UnauthorizedException;
import com.loho.trpgconsole.image.application.ImageAssetService;
import com.loho.trpgconsole.image.domain.ImageAsset;
import com.loho.trpgconsole.member.domain.Member;
import com.loho.trpgconsole.member.domain.MemberRepository;
import com.loho.trpgconsole.member.domain.MemberRole;
import com.loho.trpgconsole.member.domain.MemberStatus;

@Service
public class CharacterProfileService {

    private static final String CUSTOM_CREED_CODE = "CUSTOM";
    private static final int MAX_CUSTOM_TAGS = 20;

    private final PlayerCharacterRepository playerCharacterRepository;
    private final MemberRepository memberRepository;
    private final RaceRepository raceRepository;
    private final CharacterClassRepository characterClassRepository;
    private final SubclassRepository subclassRepository;
    private final CreedRepository creedRepository;
    private final ImageAssetService imageAssetService;

    public CharacterProfileService(
            PlayerCharacterRepository playerCharacterRepository,
            MemberRepository memberRepository,
            RaceRepository raceRepository,
            CharacterClassRepository characterClassRepository,
            SubclassRepository subclassRepository,
            CreedRepository creedRepository,
            ImageAssetService imageAssetService
    ) {
        this.playerCharacterRepository = playerCharacterRepository;
        this.memberRepository = memberRepository;
        this.raceRepository = raceRepository;
        this.characterClassRepository = characterClassRepository;
        this.subclassRepository = subclassRepository;
        this.creedRepository = creedRepository;
        this.imageAssetService = imageAssetService;
    }

    @Transactional
    public PlayerCharacter createBaseProfile(UUID requesterId, CharacterProfileCommand command) {
        Member owner = getActiveMember(requesterId);
        ensureBaseSlotAvailable(owner);

        ResolvedProfile profile = resolveProfile(command, owner.getId());
        ensureNicknameAvailable(profile.nickname());

        PlayerCharacter character = PlayerCharacter.createBase(
                owner,
                profile.nickname(),
                profile.realName(),
                command.level(),
                command.epicLevel(),
                command.cr(),
                command.gender(),
                profile.age(),
                profile.race(),
                profile.characterClass(),
                profile.subclass(),
                profile.creed(),
                profile.customCreedName(),
                profile.customCreedTag(),
                profile.customCreedSummary(),
                profile.customCreedDescription(),
                profile.portraitImage(),
                profile.fullPortraitUrl(),
                profile.thumbnailPortraitUrl(),
                profile.customTags(),
                profile.backstory()
        );

        return playerCharacterRepository.save(character);
    }

    @Transactional(readOnly = true)
    public List<PlayerCharacter> getMyProfiles(UUID requesterId) {
        getActiveMember(requesterId);
        return playerCharacterRepository.findAllByOwnerIdOrderByCreatedAtDesc(requesterId);
    }

    @Transactional(readOnly = true)
    public PlayerCharacter getProfile(UUID requesterId, UUID characterId) {
        Member requester = getActiveMember(requesterId);
        PlayerCharacter character = getDetailedCharacter(characterId);
        ensureOwnerOrStaff(requester, character);
        return character;
    }

    @Transactional
    public PlayerCharacter updateProfile(UUID requesterId, UUID characterId, CharacterProfileCommand command) {
        Member requester = getActiveMember(requesterId);
        PlayerCharacter character = getDetailedCharacter(characterId);
        ensureOwner(requester, character);

        if (!character.getStatus().canEditProfile()) {
            throw new BusinessRuleViolationException("profile cannot be edited in current status");
        }

        ImageAsset previousPortraitImage = character.getPortraitImage();
        ResolvedProfile profile = resolveProfile(command, requester.getId());
        ensureNicknameAvailableForUpdate(profile.nickname(), characterId);

        if (isDifferentPortrait(previousPortraitImage, profile.portraitImage())) {
            imageAssetService.disconnect(previousPortraitImage, requester.getId());
        }

        character.updateProfile(
                profile.nickname(),
                profile.realName(),
                command.level(),
                command.epicLevel(),
                command.cr(),
                command.gender(),
                profile.age(),
                profile.race(),
                profile.characterClass(),
                profile.subclass(),
                profile.creed(),
                profile.customCreedName(),
                profile.customCreedTag(),
                profile.customCreedSummary(),
                profile.customCreedDescription(),
                profile.portraitImage(),
                profile.fullPortraitUrl(),
                profile.thumbnailPortraitUrl(),
                profile.customTags(),
                profile.backstory()
        );

        return character;
    }

    @Transactional
    public PlayerCharacter submitProfile(UUID requesterId, UUID characterId) {
        Member requester = getActiveMember(requesterId);
        PlayerCharacter character = getDetailedCharacter(characterId);
        ensureOwner(requester, character);

        if (!character.getStatus().canSubmitProfile()) {
            throw new BusinessRuleViolationException("profile cannot be submitted in current status");
        }

        character.submitProfile();
        return character;
    }

    @Transactional(readOnly = true)
    public List<PlayerCharacter> getPendingReviewProfiles(UUID requesterId) {
        Member requester = getActiveMember(requesterId);
        ensureStaff(requester);
        return playerCharacterRepository.findAllByStatusOrderBySubmittedAtAsc(CharacterStatus.PROFILE_SUBMITTED);
    }

    @Transactional
    public PlayerCharacter approveProfile(UUID requesterId, UUID characterId) {
        Member reviewer = getActiveMember(requesterId);
        ensureStaff(reviewer);

        PlayerCharacter character = getDetailedCharacter(characterId);
        ensureSubmitted(character);
        character.approveProfile(reviewer);
        return character;
    }

    @Transactional
    public PlayerCharacter rejectProfile(UUID requesterId, UUID characterId, String reason) {
        Member reviewer = getActiveMember(requesterId);
        ensureStaff(reviewer);

        PlayerCharacter character = getDetailedCharacter(characterId);
        ensureSubmitted(character);
        character.rejectProfile(reviewer, trimRequired(reason, "reason"));
        return character;
    }

    @Transactional
    public PlayerCharacter requestDeletion(UUID requesterId, UUID characterId) {
        Member requester = getActiveMember(requesterId);
        PlayerCharacter character = getDetailedCharacter(characterId);
        ensureOwnerOrStaff(requester, character);

        if (!character.getStatus().canRequestDeletion()) {
            throw new BusinessRuleViolationException("character cannot request deletion in current status");
        }

        character.requestDeletion();
        return character;
    }

    @Transactional
    public PlayerCharacter restoreDeletion(UUID requesterId, UUID characterId) {
        Member requester = getActiveMember(requesterId);
        PlayerCharacter character = getDetailedCharacter(characterId);
        ensureOwnerOrStaff(requester, character);

        if (character.getStatus() != CharacterStatus.DELETE_PENDING) {
            throw new BusinessRuleViolationException("character is not pending deletion");
        }

        character.restoreDeletion();
        return character;
    }

    @Transactional
    public int archiveExpiredDeletionPendingProfiles(Instant now) {
        Instant cutoff = now.minusSeconds(24 * 60 * 60);
        List<PlayerCharacter> characters = playerCharacterRepository.findDeletionPendingBefore(cutoff);
        for (PlayerCharacter character : characters) {
            finalizeArchive(character);
        }
        return characters.size();
    }

    private ResolvedProfile resolveProfile(CharacterProfileCommand command, UUID ownerId) {
        Race race = raceRepository.findByCode(normalizeCode(command.raceCode()))
                .filter(Race::isActive)
                .orElseThrow(() -> new NotFoundException("race not found"));
        CharacterClass characterClass = characterClassRepository.findByCode(normalizeCode(command.characterClassCode()))
                .filter(CharacterClass::isActive)
                .orElseThrow(() -> new NotFoundException("character class not found"));
        Subclass subclass = subclassRepository.findByCode(normalizeCode(command.subclassCode()))
                .filter(Subclass::isActive)
                .orElseThrow(() -> new NotFoundException("subclass not found"));
        Creed creed = creedRepository.findByCode(normalizeCode(command.creedCode()))
                .filter(Creed::isActive)
                .orElseThrow(() -> new NotFoundException("creed not found"));

        boolean customCreed = CUSTOM_CREED_CODE.equals(creed.getCode());
        String customCreedName = customCreed ? trimRequired(command.customCreedName(), "customCreedName") : null;
        String customCreedTag = customCreed ? trimRequired(command.customCreedTag(), "customCreedTag") : null;
        String customCreedSummary = customCreed ? trimRequired(command.customCreedSummary(), "customCreedSummary") : null;
        String customCreedDescription = customCreed ? trimOptional(command.customCreedDescription()) : null;
        ImageAsset portraitImage = command.portraitImageId() == null
                ? null
                : imageAssetService.connect(command.portraitImageId(), ownerId);
        String portraitUrl = portraitImage == null ? null : imageAssetService.publicUrl(portraitImage);

        return new ResolvedProfile(
                trimRequired(command.nickname(), "nickname"),
                trimRequired(command.realName(), "realName"),
                trimRequired(command.age(), "age"),
                race,
                characterClass,
                subclass,
                creed,
                customCreedName,
                customCreedTag,
                customCreedSummary,
                customCreedDescription,
                portraitImage,
                portraitUrl == null ? trimRequired(command.fullPortraitUrl(), "fullPortraitUrl") : portraitUrl,
                portraitUrl == null ? trimRequired(command.thumbnailPortraitUrl(), "thumbnailPortraitUrl") : portraitUrl,
                normalizeCustomTags(command.customTags()),
                trimRequired(command.backstory(), "backstory")
        );
    }

    private Member getActiveMember(UUID memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new UnauthorizedException("member not found"));
        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new UnauthorizedException("member is not active");
        }
        return member;
    }

    private PlayerCharacter getDetailedCharacter(UUID characterId) {
        return playerCharacterRepository.findDetailedById(characterId)
                .orElseThrow(() -> new NotFoundException("character not found"));
    }

    private void ensureBaseSlotAvailable(Member owner) {
        long usedBaseSlots = playerCharacterRepository.countActiveBaseSlots(owner.getId());
        if (usedBaseSlots >= owner.getCharacterSlotLimit()) {
            throw new BusinessRuleViolationException("base character slot limit exceeded");
        }
    }

    private void ensureNicknameAvailable(String nickname) {
        if (playerCharacterRepository.existsByNicknameIgnoreCase(nickname)) {
            throw new DuplicateResourceException("character nickname already exists");
        }
    }

    private void ensureNicknameAvailableForUpdate(String nickname, UUID characterId) {
        if (playerCharacterRepository.existsByNicknameIgnoreCaseAndIdNot(nickname, characterId)) {
            throw new DuplicateResourceException("character nickname already exists");
        }
    }

    private void ensureOwner(Member requester, PlayerCharacter character) {
        if (!character.getOwner().getId().equals(requester.getId())) {
            throw new ForbiddenException("character is owned by another member");
        }
    }

    private void ensureOwnerOrStaff(Member requester, PlayerCharacter character) {
        if (isStaff(requester) || character.getOwner().getId().equals(requester.getId())) {
            return;
        }
        throw new ForbiddenException("character is not visible to requester");
    }

    private void ensureStaff(Member member) {
        if (!isStaff(member)) {
            throw new ForbiddenException("staff role is required");
        }
    }

    private boolean isStaff(Member member) {
        return member.getRole() == MemberRole.ADMIN || member.getRole() == MemberRole.GM;
    }

    private void ensureSubmitted(PlayerCharacter character) {
        if (character.getStatus() != CharacterStatus.PROFILE_SUBMITTED) {
            throw new BusinessRuleViolationException("profile is not waiting for review");
        }
    }

    private void finalizeArchive(PlayerCharacter character) {
        imageAssetService.disconnect(character.getPortraitImage());
        character.detachPortrait();
        character.archive();
    }

    private List<String> normalizeCustomTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return List.of();
        }
        if (tags.size() > MAX_CUSTOM_TAGS) {
            throw new BusinessRuleViolationException("custom tags cannot exceed " + MAX_CUSTOM_TAGS);
        }

        List<String> normalized = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        for (String tag : tags) {
            String trimmed = trimRequired(tag, "customTags");
            String key = trimmed.toLowerCase(Locale.ROOT);
            if (!seen.add(key)) {
                throw new BusinessRuleViolationException("custom tags must be unique");
            }
            normalized.add(trimmed);
        }
        return normalized;
    }

    private String normalizeCode(String code) {
        return trimRequired(code, "code").toUpperCase(Locale.ROOT);
    }

    private boolean isDifferentPortrait(ImageAsset current, ImageAsset next) {
        if (current == null || next == null) {
            return current != next;
        }
        return !current.getId().equals(next.getId());
    }

    private String trimRequired(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new BusinessRuleViolationException(fieldName + " is required");
        }
        return value.trim();
    }

    private String trimOptional(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }

    private record ResolvedProfile(
            String nickname,
            String realName,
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
    }
}
