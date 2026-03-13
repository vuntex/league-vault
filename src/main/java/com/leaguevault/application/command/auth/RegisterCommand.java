package com.leaguevault.application.command.auth;

import com.leaguevault.application.bus.Command;

public record RegisterCommand(
        String username,
        String email,
        String rawPassword
) implements Command<AuthResult> {}
