package com.courseregdiu.auth.dto;

public record LoginResponse(
        String accessToken,
        String tokenType,
        long expiresInMs,
        UserMeResponse user
) {
}
