package com.lohocms.auth.presentation;

import com.lohocms.auth.application.AuthSession;
import com.lohocms.member.presentation.MemberResponse;

public record AuthResponse(
        String accessToken,
        String tokenType,
        long expiresInSeconds,
        MemberResponse member
) {

    public static AuthResponse from(AuthSession session) {
        return new AuthResponse(
                session.accessToken().token(),
                "Bearer",
                session.accessToken().expiresInSeconds(),
                MemberResponse.from(session.member())
        );
    }
}

