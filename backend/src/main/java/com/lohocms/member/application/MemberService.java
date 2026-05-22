package com.lohocms.member.application;

import java.util.Locale;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.lohocms.common.exception.DuplicateResourceException;
import com.lohocms.common.exception.NotFoundException;
import com.lohocms.member.domain.Member;
import com.lohocms.member.domain.MemberRepository;

@Service
public class MemberService {

    private final MemberRepository memberRepository;

    public MemberService(MemberRepository memberRepository) {
        this.memberRepository = memberRepository;
    }

    @Transactional
    public Member registerPlayer(String email, String displayName) {
        String normalizedEmail = normalizeEmail(email);
        if (memberRepository.existsByEmail(normalizedEmail)) {
            throw new DuplicateResourceException("email already exists");
        }

        Member member = Member.createPlayer(normalizedEmail, displayName.trim());
        return memberRepository.save(member);
    }

    @Transactional(readOnly = true)
    public Member getMember(UUID memberId) {
        return memberRepository.findById(memberId)
                .orElseThrow(() -> new NotFoundException("member not found"));
    }

    private String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }
}

