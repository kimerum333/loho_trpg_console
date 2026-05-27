package com.loho.trpgconsole.talent.application;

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
import com.loho.trpgconsole.member.domain.Member;
import com.loho.trpgconsole.member.domain.MemberRepository;
import com.loho.trpgconsole.member.domain.MemberRole;
import com.loho.trpgconsole.member.domain.MemberStatus;
import com.loho.trpgconsole.talent.domain.Prop;
import com.loho.trpgconsole.talent.domain.PropRepository;
import com.loho.trpgconsole.talent.domain.Talent;
import com.loho.trpgconsole.talent.domain.TalentAcquisitionRestriction;
import com.loho.trpgconsole.talent.domain.TalentAcquisitionRestrictionType;
import com.loho.trpgconsole.talent.domain.TalentCheckStat;
import com.loho.trpgconsole.talent.domain.TalentCheckType;
import com.loho.trpgconsole.talent.domain.TalentEntryType;
import com.loho.trpgconsole.talent.domain.TalentProp;
import com.loho.trpgconsole.talent.domain.TalentPropAttribute;
import com.loho.trpgconsole.talent.domain.TalentPropType;
import com.loho.trpgconsole.talent.domain.TalentRangeType;
import com.loho.trpgconsole.talent.domain.TalentRepository;
import com.loho.trpgconsole.talent.domain.TalentTargetSelection;
import com.loho.trpgconsole.talent.domain.TalentTargetType;
import com.loho.trpgconsole.talent.domain.TalentUsageLimitFormula;
import com.loho.trpgconsole.talent.domain.TalentUsageLimitType;
import com.loho.trpgconsole.talent.presentation.TalentAcquisitionRestrictionRequest;
import com.loho.trpgconsole.talent.presentation.TalentPropRequest;
import com.loho.trpgconsole.talent.presentation.TalentRequest;

@Service
public class TalentService {

    private final TalentRepository talentRepository;
    private final MemberRepository memberRepository;
    private final PropRepository propRepository;

    public TalentService(
            TalentRepository talentRepository,
            MemberRepository memberRepository,
            PropRepository propRepository
    ) {
        this.talentRepository = talentRepository;
        this.memberRepository = memberRepository;
        this.propRepository = propRepository;
    }

    @Transactional(readOnly = true)
    public List<Talent> getActiveTalents() {
        return talentRepository.findActiveDetailedByEntryType(TalentEntryType.STANDARD);
    }

    @Transactional(readOnly = true)
    public Talent getTalent(UUID talentId) {
        return talentRepository.findDetailedById(talentId)
                .orElseThrow(() -> new NotFoundException("talent not found"));
    }

    @Transactional
    public Talent createTalent(UUID requesterId, TalentRequest request) {
        ensureStaff(requesterId);
        TalentValues values = resolve(request);
        ensureUniqueForCreate(values.code(), values.name());
        Talent talent = Talent.create(
                values.code(),
                values.name(),
                values.entryType(),
                values.maxSr(),
                request.timing(),
                values.timingRaw(),
                request.checkType(),
                values.checkRaw(),
                values.myContestStat(),
                values.myCheckModifier(),
                values.opponentContestStat(),
                values.opponentCheckModifier(),
                request.rangeType(),
                values.rangeRaw(),
                values.rangeSquares(),
                values.rangeFormula(),
                request.targetType(),
                values.targetRaw(),
                values.targetNumber(),
                values.targetFormula(),
                values.targetSelection(),
                request.hateCost(),
                request.fateCost(),
                values.costRaw(),
                request.trainingTalent(),
                request.talentKind(),
                request.attackType(),
                request.usageLimitType(),
                values.usageLimitFormula(),
                values.usageLimitNumber(),
                values.usageLimitRaw(),
                values.description(),
                request.displayOrder(),
                request.active()
        );
        talent.replaceProps(createProps(talent, values.props()));
        talent.replaceTags(values.tags());
        talent.replaceAcquisitionRestrictions(createAcquisitionRestrictions(talent, values.acquisitionRestrictions()));
        talent.replaceGrantedExPowers(resolveGrantedExPowers(values.grantedExPowerIds(), null));
        return talentRepository.save(talent);
    }

    @Transactional
    public Talent updateTalent(UUID requesterId, UUID talentId, TalentRequest request) {
        ensureStaff(requesterId);
        Talent talent = getTalent(talentId);
        TalentValues values = resolve(request);
        ensureUniqueForUpdate(talentId, values.code(), values.name());
        talent.update(
                values.code(),
                values.name(),
                values.entryType(),
                values.maxSr(),
                request.timing(),
                values.timingRaw(),
                request.checkType(),
                values.checkRaw(),
                values.myContestStat(),
                values.myCheckModifier(),
                values.opponentContestStat(),
                values.opponentCheckModifier(),
                request.rangeType(),
                values.rangeRaw(),
                values.rangeSquares(),
                values.rangeFormula(),
                request.targetType(),
                values.targetRaw(),
                values.targetNumber(),
                values.targetFormula(),
                values.targetSelection(),
                request.hateCost(),
                request.fateCost(),
                values.costRaw(),
                request.trainingTalent(),
                request.talentKind(),
                request.attackType(),
                request.usageLimitType(),
                values.usageLimitFormula(),
                values.usageLimitNumber(),
                values.usageLimitRaw(),
                values.description(),
                request.displayOrder(),
                request.active()
        );
        talent.replaceProps(createProps(talent, values.props()));
        talent.replaceTags(values.tags());
        talent.replaceAcquisitionRestrictions(createAcquisitionRestrictions(talent, values.acquisitionRestrictions()));
        talent.replaceGrantedExPowers(resolveGrantedExPowers(values.grantedExPowerIds(), talent.getId()));
        return talent;
    }

    private TalentValues resolve(TalentRequest request) {
        String code = normalizeCode(request.code());
        String name = trimRequired(request.name(), "name");
        String description = trimRequired(request.description(), "description");
        TalentEntryType entryType = requireNonNull(request.entryType(), "entryType");
        int maxSr = request.maxSr();
        if (entryType == TalentEntryType.EX_POWER && maxSr != 1) {
            throw new BusinessRuleViolationException("ex power maxSr must be 1");
        }
        List<UUID> grantedExPowerIds = request.grantedExPowerIds() == null
                ? List.of()
                : request.grantedExPowerIds();
        if (entryType == TalentEntryType.EX_POWER && !grantedExPowerIds.isEmpty()) {
            throw new BusinessRuleViolationException("ex power cannot grant another ex power");
        }

        String timingRaw = trimOptional(request.timingRaw());
        String checkRaw = trimOptional(request.checkRaw());
        TalentCheckStat myContestStat = null;
        String myCheckModifier = null;
        TalentCheckStat opponentContestStat = null;
        String opponentCheckModifier = null;
        if (request.checkType() == TalentCheckType.CONTEST || request.checkType() == TalentCheckType.BASIC) {
            myContestStat = requireNonNull(request.myContestStat(), "myContestStat");
            myCheckModifier = trimOptional(request.myCheckModifier());
            opponentContestStat = request.opponentContestStat();
            opponentCheckModifier = trimOptional(request.opponentCheckModifier());
            if (request.checkType() == TalentCheckType.CONTEST && opponentContestStat == null) {
                throw new BusinessRuleViolationException("opponentContestStat is required");
            }
            if (request.checkType() == TalentCheckType.BASIC
                    && opponentContestStat == null
                    && opponentCheckModifier == null) {
                throw new BusinessRuleViolationException("opponentContestStat or opponentCheckModifier is required");
            }
        }

        String rangeRaw = trimOptional(request.rangeRaw());
        Integer rangeSquares = null;
        String rangeFormula = null;
        if (request.rangeType() == TalentRangeType.SQUARES) {
            rangeSquares = request.rangeSquares();
            rangeFormula = trimOptional(request.rangeFormula());
            if (rangeSquares == null && rangeFormula == null) {
                throw new BusinessRuleViolationException("rangeSquares or rangeFormula is required");
            }
            if (rangeSquares != null) {
                requirePositive(rangeSquares, "rangeSquares");
            }
        }

        String targetRaw = trimOptional(request.targetRaw());
        Integer targetNumber = null;
        String targetFormula = null;
        TalentTargetSelection targetSelection = null;
        if (request.targetType() == TalentTargetType.UNITS) {
            targetNumber = request.targetNumber();
            targetFormula = trimOptional(request.targetFormula());
            if (targetNumber == null && targetFormula == null) {
                throw new BusinessRuleViolationException("targetNumber or targetFormula is required");
            }
            if (targetNumber != null) {
                requirePositive(targetNumber, "targetNumber");
            }
        } else if (request.targetType() == TalentTargetType.AREA) {
            targetSelection = requireNonNull(request.targetSelection(), "targetSelection");
        } else if (request.targetType() == TalentTargetType.WIDE_AREA || request.targetType() == TalentTargetType.LINE) {
            targetNumber = request.targetNumber();
            targetFormula = trimOptional(request.targetFormula());
            if (targetNumber == null && targetFormula == null) {
                throw new BusinessRuleViolationException("targetNumber or targetFormula is required");
            }
            if (targetNumber != null) {
                requirePositive(targetNumber, "targetNumber");
            }
            targetSelection = requireNonNull(request.targetSelection(), "targetSelection");
        }

        String costRaw = trimOptional(request.costRaw());
        TalentUsageLimitFormula usageLimitFormula = null;
        Integer usageLimitNumber = null;
        String usageLimitRaw = trimOptional(request.usageLimitRaw());
        if (request.usageLimitType() != TalentUsageLimitType.UNLIMITED) {
            usageLimitFormula = requireNonNull(request.usageLimitFormula(), "usageLimitFormula");
            if (usageLimitFormula != TalentUsageLimitFormula.SR) {
                usageLimitNumber = requirePositive(request.usageLimitNumber(), "usageLimitNumber");
            }
        }

        return new TalentValues(
                code,
                name,
                entryType,
                maxSr,
                timingRaw,
                checkRaw,
                myContestStat,
                myCheckModifier,
                opponentContestStat,
                opponentCheckModifier,
                rangeRaw,
                rangeSquares,
                rangeFormula,
                targetRaw,
                targetNumber,
                targetFormula,
                targetSelection,
                usageLimitFormula,
                usageLimitNumber,
                costRaw,
                usageLimitRaw,
                description,
                resolveTags(request.tags()),
                resolveAcquisitionRestrictions(request.acquisitionRestrictions()),
                resolveProps(request.props()),
                grantedExPowerIds
        );
    }

    private List<TalentPropValues> resolveProps(List<TalentPropRequest> props) {
        if (props == null || props.isEmpty()) {
            return List.of();
        }
        List<TalentPropValues> resolved = new ArrayList<>();
        for (TalentPropRequest prop : props) {
            String propCode = normalizeOptionalCode(prop.propCode());
            Prop propMaster = propCode == null
                    ? null
                    : propRepository.findByCode(propCode)
                            .orElseThrow(() -> new NotFoundException("prop not found"));
            Integer pr = prop.pr();
            String prFormula = trimOptional(prop.prFormula());
            if (pr == null && prFormula == null) {
                throw new BusinessRuleViolationException("prop.pr or prop.prFormula is required");
            }
            if (pr != null) {
                requirePositive(pr, "prop.pr");
            }
            resolved.add(new TalentPropValues(
                    propMaster,
                    trimRequired(prop.name(), "prop.name"),
                    pr,
                    prFormula,
                    requireNonNull(prop.propType(), "prop.propType"),
                    requireNonNull(prop.attribute(), "prop.attribute"),
                    prop.destructible(),
                    prop.trap(),
                    prop.disarmDifficulty(),
                    prop.analysisDifficulty(),
                    trimRequired(prop.description(), "prop.description"),
                    trimOptional(prop.rawText()),
                    prop.displayOrder()
            ));
        }
        return resolved;
    }

    private List<String> resolveTags(List<String> tags) {
        if (tags == null || tags.isEmpty()) {
            return List.of();
        }
        List<String> resolved = new ArrayList<>();
        Set<String> seen = new LinkedHashSet<>();
        for (String tag : tags) {
            String trimmed = trimRequired(tag, "tag");
            String key = trimmed.toLowerCase(Locale.ROOT);
            if (seen.add(key)) {
                resolved.add(trimmed);
            }
        }
        return resolved;
    }

    private List<TalentAcquisitionRestrictionValues> resolveAcquisitionRestrictions(
            List<TalentAcquisitionRestrictionRequest> restrictions
    ) {
        if (restrictions == null || restrictions.isEmpty()) {
            return List.of();
        }
        List<TalentAcquisitionRestrictionValues> resolved = new ArrayList<>();
        for (TalentAcquisitionRestrictionRequest restriction : restrictions) {
            TalentAcquisitionRestrictionType restrictionType = requireNonNull(
                    restriction.restrictionType(),
                    "restriction.restrictionType"
            );
            resolved.add(new TalentAcquisitionRestrictionValues(
                    restrictionType,
                    normalizeOptionalCode(restriction.referenceCode()),
                    trimRequired(restriction.displayText(), "restriction.displayText"),
                    trimRequired(restriction.rawText(), "restriction.rawText"),
                    restriction.displayOrder()
            ));
        }
        return resolved;
    }

    private List<TalentProp> createProps(Talent talent, List<TalentPropValues> props) {
        return props.stream()
                .map(prop -> new TalentProp(
                        talent,
                        prop.propMaster(),
                        prop.name(),
                        prop.pr(),
                        prop.prFormula(),
                        prop.propType(),
                        prop.attribute(),
                        prop.destructible(),
                        prop.trap(),
                        prop.disarmDifficulty(),
                        prop.analysisDifficulty(),
                        prop.description(),
                        prop.rawText(),
                        prop.displayOrder()
                ))
                .toList();
    }

    private List<TalentAcquisitionRestriction> createAcquisitionRestrictions(
            Talent talent,
            List<TalentAcquisitionRestrictionValues> restrictions
    ) {
        return restrictions.stream()
                .map(restriction -> new TalentAcquisitionRestriction(
                        talent,
                        restriction.restrictionType(),
                        restriction.referenceCode(),
                        restriction.displayText(),
                        restriction.rawText(),
                        restriction.displayOrder()
                ))
                .toList();
    }

    private List<Talent> resolveGrantedExPowers(List<UUID> exPowerIds, UUID sourceTalentId) {
        if (exPowerIds == null || exPowerIds.isEmpty()) {
            return List.of();
        }
        List<Talent> exPowers = new ArrayList<>();
        Set<UUID> seen = new LinkedHashSet<>();
        for (UUID exPowerId : exPowerIds) {
            if (!seen.add(exPowerId)) {
                throw new BusinessRuleViolationException("granted ex powers must be unique");
            }
            if (sourceTalentId != null && sourceTalentId.equals(exPowerId)) {
                throw new BusinessRuleViolationException("talent cannot grant itself as ex power");
            }
            Talent exPower = talentRepository.findDetailedById(exPowerId)
                    .orElseThrow(() -> new NotFoundException("ex power not found"));
            if (exPower.getEntryType() != TalentEntryType.EX_POWER) {
                throw new BusinessRuleViolationException("granted talent must be an ex power");
            }
            exPowers.add(exPower);
        }
        return exPowers;
    }

    private void ensureUniqueForCreate(String code, String name) {
        if (talentRepository.existsByCode(code)) {
            throw new DuplicateResourceException("talent code already exists");
        }
        if (talentRepository.existsByNameIgnoreCase(name)) {
            throw new DuplicateResourceException("talent name already exists");
        }
    }

    private void ensureUniqueForUpdate(UUID talentId, String code, String name) {
        if (talentRepository.existsByCodeAndIdNot(code, talentId)) {
            throw new DuplicateResourceException("talent code already exists");
        }
        if (talentRepository.existsByNameIgnoreCaseAndIdNot(name, talentId)) {
            throw new DuplicateResourceException("talent name already exists");
        }
    }

    private void ensureStaff(UUID requesterId) {
        Member requester = memberRepository.findById(requesterId)
                .orElseThrow(() -> new UnauthorizedException("member not found"));
        if (requester.getStatus() != MemberStatus.ACTIVE) {
            throw new UnauthorizedException("member is not active");
        }
        if (requester.getRole() != MemberRole.ADMIN && requester.getRole() != MemberRole.GM) {
            throw new ForbiddenException("staff role is required");
        }
    }

    private String normalizeCode(String code) {
        return trimRequired(code, "code").toUpperCase(Locale.ROOT);
    }

    private String normalizeOptionalCode(String code) {
        String trimmed = trimOptional(code);
        return trimmed == null ? null : trimmed.toUpperCase(Locale.ROOT);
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

    private <T> T requireNonNull(T value, String fieldName) {
        if (value == null) {
            throw new BusinessRuleViolationException(fieldName + " is required");
        }
        return value;
    }

    private Integer requirePositive(Integer value, String fieldName) {
        if (value == null || value <= 0) {
            throw new BusinessRuleViolationException(fieldName + " must be positive");
        }
        return value;
    }

    private record TalentValues(
            String code,
            String name,
            TalentEntryType entryType,
            int maxSr,
            String timingRaw,
            String checkRaw,
            TalentCheckStat myContestStat,
            String myCheckModifier,
            TalentCheckStat opponentContestStat,
            String opponentCheckModifier,
            String rangeRaw,
            Integer rangeSquares,
            String rangeFormula,
            String targetRaw,
            Integer targetNumber,
            String targetFormula,
            TalentTargetSelection targetSelection,
            TalentUsageLimitFormula usageLimitFormula,
            Integer usageLimitNumber,
            String costRaw,
            String usageLimitRaw,
            String description,
            List<String> tags,
            List<TalentAcquisitionRestrictionValues> acquisitionRestrictions,
            List<TalentPropValues> props,
            List<UUID> grantedExPowerIds
    ) {
    }

    private record TalentPropValues(
            Prop propMaster,
            String name,
            Integer pr,
            String prFormula,
            TalentPropType propType,
            TalentPropAttribute attribute,
            boolean destructible,
            boolean trap,
            Integer disarmDifficulty,
            Integer analysisDifficulty,
            String description,
            String rawText,
            int displayOrder
    ) {
    }

    private record TalentAcquisitionRestrictionValues(
            TalentAcquisitionRestrictionType restrictionType,
            String referenceCode,
            String displayText,
            String rawText,
            int displayOrder
    ) {
    }
}
