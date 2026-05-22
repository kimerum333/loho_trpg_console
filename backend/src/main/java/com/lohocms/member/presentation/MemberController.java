package com.lohocms.member.presentation;

import java.net.URI;
import java.util.UUID;

import jakarta.validation.Valid;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.lohocms.member.application.MemberService;
import com.lohocms.member.domain.Member;

@RestController
@RequestMapping("/api/members")
public class MemberController {

    private final MemberService memberService;

    public MemberController(MemberService memberService) {
        this.memberService = memberService;
    }

    @PostMapping
    public ResponseEntity<MemberResponse> registerPlayer(@Valid @RequestBody CreateMemberRequest request) {
        Member member = memberService.registerPlayer(request.email(), request.displayName());
        return ResponseEntity
                .created(URI.create("/api/members/" + member.getId()))
                .body(MemberResponse.from(member));
    }

    @GetMapping("/{memberId}")
    public MemberResponse getMember(@PathVariable UUID memberId) {
        return MemberResponse.from(memberService.getMember(memberId));
    }
}

