package com.leaguevault.application.command.match;

import com.leaguevault.application.bus.Command;

import java.util.UUID;

/**
 * Manueller Match-Sync-Trigger (HIGH-Priorität).
 * Wird aufgerufen wenn ein User seinen Account öffnet.
 */
public record SyncMatchesCommand(
        UUID accountId,
        UUID userId
) implements Command<Integer> {}   // Returns: Anzahl neu gespeicherter Matches}
