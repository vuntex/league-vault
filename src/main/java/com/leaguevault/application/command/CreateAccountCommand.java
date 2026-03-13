package com.leaguevault.application.command;

import com.leaguevault.application.bus.Command;

import java.util.UUID;

public record CreateAccountCommand(
        UUID userId,
        String summonerName,
        String tagLine,
        String region,
        String rawPassword
) implements Command<UUID> {
}
