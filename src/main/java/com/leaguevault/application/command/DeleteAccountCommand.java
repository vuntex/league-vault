package com.leaguevault.application.command;

import com.leaguevault.application.bus.Command;

import java.util.UUID;

public record DeleteAccountCommand(
        UUID accountId,
        UUID userId          // für Ownership-Check
) implements Command<Void> {}
