package com.leaguevault.application.command.auth;

import com.leaguevault.application.bus.Command;

public record LoginCommand(
        String username,
        String rawPassword
) implements Command<AuthResult> {}
