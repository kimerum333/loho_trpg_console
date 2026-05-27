package com.loho.trpgconsole.talent.presentation;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.loho.trpgconsole.talent.application.TalentService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/talents")
public class TalentController {

    private final TalentService talentService;

    public TalentController(TalentService talentService) {
        this.talentService = talentService;
    }

    @GetMapping
    public List<TalentResponse> getTalents() {
        return talentService.getActiveTalents().stream()
                .map(TalentResponse::from)
                .toList();
    }

    @GetMapping("/{talentId}")
    public TalentResponse getTalent(@PathVariable UUID talentId) {
        return TalentResponse.from(talentService.getTalent(talentId));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public TalentResponse create(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody TalentRequest request
    ) {
        return TalentResponse.from(talentService.createTalent(currentMemberId(jwt), request));
    }

    @PutMapping("/{talentId}")
    public TalentResponse update(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID talentId,
            @Valid @RequestBody TalentRequest request
    ) {
        return TalentResponse.from(talentService.updateTalent(currentMemberId(jwt), talentId, request));
    }

    private UUID currentMemberId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
