package com.loho.trpgconsole.auth.presentation;

import com.loho.trpgconsole.auth.application.AuthSession;
import com.loho.trpgconsole.member.presentation.MemberResponse;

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

