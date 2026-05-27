package com.loho.trpgconsole.item.presentation;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.loho.trpgconsole.item.application.PrefixEffectSubmissionService;

/**
 * Any authenticated member can propose a prefix effect and review their own
 * submission history. Approval and editing happen on the admin side.
 */
@RestController
@RequestMapping("/api/prefix-effect-submissions")
public class PrefixEffectSubmissionController {

    private final PrefixEffectSubmissionService submissionService;

    public PrefixEffectSubmissionController(PrefixEffectSubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PrefixEffectSubmissionResponse submit(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody PrefixEffectFormRequest request
    ) {
        return PrefixEffectSubmissionResponse.from(
                submissionService.submit(currentMemberId(jwt), request.toCommand())
        );
    }

    @GetMapping("/mine")
    public List<PrefixEffectSubmissionResponse> getMine(@AuthenticationPrincipal Jwt jwt) {
        return submissionService.getMySubmissions(currentMemberId(jwt)).stream()
                .map(PrefixEffectSubmissionResponse::from)
                .toList();
    }

    private UUID currentMemberId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
