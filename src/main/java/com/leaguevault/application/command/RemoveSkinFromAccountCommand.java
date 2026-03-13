package com.leaguevault.application.command;

import com.leaguevault.application.bus.Command;

import java.util.UUID;

public record RemoveSkinFromAccountCommand(
        UUID accountId,
        UUID skinId,
        UUID userId
) implements Command<Void> {}
