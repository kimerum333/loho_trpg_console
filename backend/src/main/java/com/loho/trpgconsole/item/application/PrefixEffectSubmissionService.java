package com.loho.trpgconsole.item.application;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.loho.trpgconsole.common.exception.BusinessRuleViolationException;
import com.loho.trpgconsole.common.exception.DuplicateResourceException;
import com.loho.trpgconsole.common.exception.ForbiddenException;
import com.loho.trpgconsole.common.exception.NotFoundException;
import com.loho.trpgconsole.common.exception.UnauthorizedException;
import com.loho.trpgconsole.item.domain.PrefixEffect;
import com.loho.trpgconsole.item.domain.PrefixEffectRepository;
import com.loho.trpgconsole.item.domain.PrefixEffectSubmission;
import com.loho.trpgconsole.item.domain.PrefixEffectSubmissionRepository;
import com.loho.trpgconsole.member.domain.Member;
import com.loho.trpgconsole.member.domain.MemberRepository;
import com.loho.trpgconsole.member.domain.MemberRole;
import com.loho.trpgconsole.member.domain.MemberStatus;

@Service
public class PrefixEffectSubmissionService {

    private static final int MAX_MAGIC_GRADE = 99;
    private static final int MAX_NAME_LENGTH = 100;
    private static final int MAX_APPLICABLE_RAW_LENGTH = 255;
    private static final int MAX_EXCLUSIVE_REQUIREMENT_LENGTH = 100;
    private static final int MAX_APPLICABLE_ITEM_NAMES_LENGTH = 255;
    private static final int MAX_ITEM_NAMES = 30;

    private final PrefixEffectSubmissionRepository submissionRepository;
    private final PrefixEffectRepository prefixEffectRepository;
    private final MemberRepository memberRepository;

    public PrefixEffectSubmissionService(
            PrefixEffectSubmissionRepository submissionRepository,
            PrefixEffectRepository prefixEffectRepository,
            MemberRepository memberRepository
    ) {
        this.submissionRepository = submissionRepository;
        this.prefixEffectRepository = prefixEffectRepository;
        this.memberRepository = memberRepository;
    }

    @Transactional
    public PrefixEffectSubmission submit(UUID requesterId, PrefixEffectCommand command) {
        Member submitter = getActiveMember(requesterId);
        NormalizedPrefix normalized = normalize(command);

        PrefixEffectSubmission submission = PrefixEffectSubmission.create(
                submitter,
                normalized.name(),
                normalized.magicGrade(),
                normalized.repeatable(),
                normalized.applicableRaw(),
                normalized.exclusiveRequirementRaw(),
                normalized.applicableItemNames(),
                normalized.uniquePossessionLimit(),
                normalized.effect()
        );
        return submissionRepository.save(submission);
    }

    @Transactional(readOnly = true)
    public List<PrefixEffectSubmission> getMySubmissions(UUID requesterId) {
        getActiveMember(requesterId);
        return submissionRepository.findDetailedBySubmitter(requesterId);
    }

    @Transactional(readOnly = true)
    public List<PrefixEffectSubmission> getAllSubmissions(UUID requesterId) {
        ensureAdmin(getActiveMember(requesterId));
        return submissionRepository.findAllDetailed();
    }

    @Transactional
    public PrefixEffectSubmission approve(UUID requesterId, UUID submissionId, PrefixEffectCommand command) {
        Member reviewer = ensureAdmin(getActiveMember(requesterId));
        PrefixEffectSubmission submission = getPendingSubmission(submissionId);

        PrefixEffect master = createMaster(command, submission.getSubmittedBy(), reviewer);
        submission.approve(reviewer, master.getId(), null);
        return submission;
    }

    @Transactional
    public PrefixEffectSubmission reject(UUID requesterId, UUID submissionId, String reason) {
        Member reviewer = ensureAdmin(getActiveMember(requesterId));
        PrefixEffectSubmission submission = getPendingSubmission(submissionId);

        submission.reject(reviewer, trimRequired(reason, "reason"));
        return submission;
    }

    @Transactional
    public PrefixEffect createDirect(UUID requesterId, PrefixEffectCommand command) {
        Member admin = ensureAdmin(getActiveMember(requesterId));
        return createMaster(command, null, admin);
    }

    private PrefixEffect createMaster(PrefixEffectCommand command, Member submittedBy, Member approvedBy) {
        NormalizedPrefix normalized = normalize(command);
        if (prefixEffectRepository.existsByNameIgnoreCase(normalized.name())) {
            throw new DuplicateResourceException("prefix effect name already exists");
        }

        int displayOrder = prefixEffectRepository.findMaxDisplayOrder() + 1;
        PrefixEffect master = PrefixEffect.create(
                generateCode(normalized.name()),
                normalized.name(),
                normalized.magicGrade(),
                normalized.repeatable(),
                normalized.applicableRaw(),
                normalized.exclusiveRequirementRaw(),
                normalized.applicableItemNames(),
                normalized.uniquePossessionLimit(),
                normalized.effect(),
                null,
                null,
                displayOrder,
                true
        );
        master.assignProvenance(submittedBy, approvedBy);
        return prefixEffectRepository.save(master);
    }

    private PrefixEffectSubmission getPendingSubmission(UUID submissionId) {
        PrefixEffectSubmission submission = submissionRepository.findDetailedById(submissionId)
                .orElseThrow(() -> new NotFoundException("prefix effect submission not found"));
        if (!submission.getStatus().isPending()) {
            throw new BusinessRuleViolationException("submission is not waiting for review");
        }
        return submission;
    }

    private NormalizedPrefix normalize(PrefixEffectCommand command) {
        if (command == null) {
            throw new BusinessRuleViolationException("prefix effect payload is required");
        }
        String name = trimRequired(command.name(), "name");
        ensureMaxLength(name, MAX_NAME_LENGTH, "name");

        if (command.magicGrade() < 0 || command.magicGrade() > MAX_MAGIC_GRADE) {
            throw new BusinessRuleViolationException("magicGrade must be between 0 and " + MAX_MAGIC_GRADE);
        }

        String applicableRaw = trimRequired(command.applicableRaw(), "applicableRaw");
        ensureMaxLength(applicableRaw, MAX_APPLICABLE_RAW_LENGTH, "applicableRaw");

        String exclusiveRequirementRaw = trimOptional(command.exclusiveRequirementRaw());
        if (exclusiveRequirementRaw != null) {
            ensureMaxLength(exclusiveRequirementRaw, MAX_EXCLUSIVE_REQUIREMENT_LENGTH, "exclusiveRequirementRaw");
        }

        String applicableItemNames = joinItemNames(command.applicableItemNames());

        String effect = trimRequired(command.effect(), "effect");

        return new NormalizedPrefix(
                name,
                command.magicGrade(),
                command.repeatable(),
                applicableRaw,
                exclusiveRequirementRaw,
                applicableItemNames,
                command.uniquePossessionLimit(),
                effect
        );
    }

    private String joinItemNames(List<String> itemNames) {
        if (itemNames == null || itemNames.isEmpty()) {
            return null;
        }
        if (itemNames.size() > MAX_ITEM_NAMES) {
            throw new BusinessRuleViolationException("applicableItemNames cannot exceed " + MAX_ITEM_NAMES);
        }

        List<String> normalized = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        for (String itemName : itemNames) {
            String trimmed = trimOptional(itemName);
            if (trimmed == null) {
                continue;
            }
            if (seen.add(trimmed.toLowerCase(Locale.ROOT))) {
                normalized.add(trimmed);
            }
        }
        if (normalized.isEmpty()) {
            return null;
        }

        String joined = String.join(", ", normalized);
        ensureMaxLength(joined, MAX_APPLICABLE_ITEM_NAMES_LENGTH, "applicableItemNames");
        return joined;
    }

    private Member getActiveMember(UUID memberId) {
        Member member = memberRepository.findById(memberId)
                .orElseThrow(() -> new UnauthorizedException("member not found"));
        if (member.getStatus() != MemberStatus.ACTIVE) {
            throw new UnauthorizedException("member is not active");
        }
        return member;
    }

    private Member ensureAdmin(Member member) {
        if (member.getRole() != MemberRole.ADMIN) {
            throw new ForbiddenException("admin role is required");
        }
        return member;
    }

    private void ensureMaxLength(String value, int maxLength, String fieldName) {
        if (value.length() > maxLength) {
            throw new BusinessRuleViolationException(fieldName + " must be at most " + maxLength + " characters");
        }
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

    private String generateCode(String name) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(name.getBytes(StandardCharsets.UTF_8));
            StringBuilder builder = new StringBuilder("PREFIX_");
            for (int index = 0; index < 8; index++) {
                builder.append(String.format(Locale.ROOT, "%02X", hash[index]));
            }
            return builder.toString();
        } catch (NoSuchAlgorithmException exception) {
            throw new IllegalStateException("SHA-256 is unavailable", exception);
        }
    }

    private record NormalizedPrefix(
            String name,
            int magicGrade,
            boolean repeatable,
            String applicableRaw,
            String exclusiveRequirementRaw,
            String applicableItemNames,
            boolean uniquePossessionLimit,
            String effect
    ) {
    }
}
