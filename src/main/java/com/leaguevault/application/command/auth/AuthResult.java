package com.leaguevault.application.command.auth;

import java.util.UUID;

public record AuthResult(
        String accessToken,
        String username,
        UUID userId
) {}
