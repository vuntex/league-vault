package com.leaguevault.application.command;

import com.leaguevault.application.bus.Command;

import java.util.UUID;

public record RefreshAccountRankCommand(
        UUID accountId,
        UUID userId
) implements Command<Void> {}
