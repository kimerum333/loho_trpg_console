package com.loho.trpgconsole.item.presentation;

import java.util.List;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.loho.trpgconsole.item.application.PrefixEffectSubmissionService;

/**
 * Admin-only prefix effect management: review member submissions (approve with
 * edits or reject) and add prefix effects directly. All paths sit under
 * {@code /api/admin/**}, which the security config restricts to the ADMIN role.
 */
@RestController
@RequestMapping("/api/admin/prefix-effects")
public class AdminPrefixEffectController {

    private final PrefixEffectSubmissionService submissionService;

    public AdminPrefixEffectController(PrefixEffectSubmissionService submissionService) {
        this.submissionService = submissionService;
    }

    @GetMapping("/submissions")
    public List<PrefixEffectSubmissionResponse> getSubmissions(@AuthenticationPrincipal Jwt jwt) {
        return submissionService.getAllSubmissions(currentMemberId(jwt)).stream()
                .map(PrefixEffectSubmissionResponse::from)
                .toList();
    }

    @PostMapping("/submissions/{submissionId}/approve")
    public PrefixEffectSubmissionResponse approve(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID submissionId,
            @Valid @RequestBody PrefixEffectFormRequest request
    ) {
        return PrefixEffectSubmissionResponse.from(
                submissionService.approve(currentMemberId(jwt), submissionId, request.toCommand())
        );
    }

    @PostMapping("/submissions/{submissionId}/reject")
    public PrefixEffectSubmissionResponse reject(
            @AuthenticationPrincipal Jwt jwt,
            @PathVariable UUID submissionId,
            @Valid @RequestBody RejectPrefixEffectRequest request
    ) {
        return PrefixEffectSubmissionResponse.from(
                submissionService.reject(currentMemberId(jwt), submissionId, request.reason())
        );
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PrefixEffectResponse createDirect(
            @AuthenticationPrincipal Jwt jwt,
            @Valid @RequestBody PrefixEffectFormRequest request
    ) {
        return PrefixEffectResponse.from(
                submissionService.createDirect(currentMemberId(jwt), request.toCommand())
        );
    }

    private UUID currentMemberId(Jwt jwt) {
        return UUID.fromString(jwt.getSubject());
    }
}
