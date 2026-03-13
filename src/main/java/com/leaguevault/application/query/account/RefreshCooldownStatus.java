package com.leaguevault.application.query.account;

import java.time.Instant;

public record RefreshCooldownStatus(
        boolean canRefresh,
        Instant availableAt,      // null wenn sofort möglich
        long secondsRemaining
) {
    public static RefreshCooldownStatus available() {
        return new RefreshCooldownStatus(true, null, 0);
    }

    public static RefreshCooldownStatus cooldown(Instant availableAt) {
        long secs = Math.max(0,
                availableAt.getEpochSecond() - Instant.now().getEpochSecond());
        return new RefreshCooldownStatus(false, availableAt, secs);
    }
}