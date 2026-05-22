package com.lohocms.auth.application;

import com.lohocms.member.domain.Member;

public record AuthSession(
        AccessTokenService.IssuedAccessToken accessToken,
        IssuedRefreshToken refreshToken,
        Member member
) {
}

