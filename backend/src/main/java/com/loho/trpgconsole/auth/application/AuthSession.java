package com.loho.trpgconsole.auth.application;

import com.loho.trpgconsole.member.domain.Member;

public record AuthSession(
        AccessTokenService.IssuedAccessToken accessToken,
        IssuedRefreshToken refreshToken,
        Member member
) {
}

