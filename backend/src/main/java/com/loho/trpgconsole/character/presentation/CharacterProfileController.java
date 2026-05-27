package com.loho.trpgconsole.character.presentation;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.security.core.annotation.AuthenticationPrincipal;

import com.loho.trpgconsole.character.application.CharacterProfileService;

@RestController
@RequestMapping("/api/characters")
public class CharacterProfileController {

    private final CharacterProfileService characterProfileService;

    public CharacterProfileController(CharacterProfileService characterProfileService) {
        this.characterProfileService = characterProfileService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CharacterProfileResponse create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody SaveCharacterProfileRequest request
    ) {
        return CharacterProfileResponse.from(
                characterProfileService.createBaseProfile(currentMemberId(jwt), request.toCommand())
        );
    }

    @GetMapping("/mine")
    public List<CharacterProfileResponse> getMine(@AuthenticationPrincipal Jwt jwt) {
        return characterProfileService.getMyProfiles(currentMemberId(jwt)).stream()
                .map(CharacterProfileResponse::from)
                .toList();
    }

    @GetMapping("/pending-review")
    public List<CharacterProfileResponse> getPendingReview(@AuthenticationPrincipal Jwt jwt) {
        return characterProfileService.getPendingReviewProfiles(currentMemberId(jwt)).stream()
                .map(CharacterProfileResponse::from)
                .toList();
    }

    @GetMapping("/{characterId}")
    public CharacterProfileResponse get(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID characterId
    ) {
        return CharacterProfileResponse.from(characterProfileService.getProfile(currentMemberId(jwt), characterId));
    }

    @PutMapping("/{characterId}")
    public CharacterProfileResponse update(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID characterId,
            @Valid @RequestBody SaveCharacterProfileRequest request
    ) {
        return CharacterProfileResponse.from(
                characterProfileService.updateProfile(currentMemberId(jwt), characterId, request.toCommand())
        );
    }

    @PostMapping("/{characterId}/submit")
    public CharacterProfileResponse submit(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID characterId
    ) {
        return CharacterProfileResponse.from(characterProfileService.submitProfile(currentMemberId(jwt), characterId));
    }

    @PostMapping("/{characterId}/approve")
    public CharacterProfileResponse approve(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID characterId
    ) {
        return CharacterProfileResponse.from(characterProfileService.approveProfile(currentMemberId(jwt), characterId));
    }

    @PostMapping("/{characterId}/reject")
    public CharacterProfileResponse reject(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID characterId,
            @Valid @RequestBody RejectCharacterProfileRequest request
    ) {
        return CharacterProfileResponse.from(
                characterProfileService.rejectProfile(currentMemberId(jwt), characterId, request.reason())
        );
    }

    @PostMapping("/{characterId}/delete-request")
    public CharacterProfileResponse requestDeletion(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID characterId
    ) {
        return CharacterProfileResponse.from(characterProfileService.requestDeletion(currentMemberId(jwt), characterId));
    }

    @PostMapping("/{characterId}/restore-deletion")
    public CharacterProfileResponse restoreDeletion(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID characterId
    ) {
        return CharacterProfileResponse.from(characterProfileService.restoreDeletion(currentMemberId(jwt), characterId));
    }

    private UUID currentMemberId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
