package com.leaguevault.presentation.rest.dto.response;

import java.util.UUID;

public record AuthResponse(
        String accessToken,
        String tokenType,
        String username,
        UUID userId
) {
    public static AuthResponse of(String token, String username, UUID userId) {
        return new AuthResponse(token, "Bearer", username, userId);
    }
}
