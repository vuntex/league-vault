package com.leaguevault.domain.exception;

import lombok.Getter;

import java.time.Instant;

/**
 * Wird geworfen wenn ein Rank-Refresh zu früh angefragt wird.
 * Enthält den Zeitpunkt ab dem ein neuer Refresh erlaubt ist.
 */
@Getter
public class RefreshCooldownException extends RuntimeException {

    private final Instant availableAt;

    public RefreshCooldownException(Instant availableAt) {
        super("Rank-Refresh noch nicht verfügbar");
        this.availableAt = availableAt;
    }

    public long getSecondsRemaining() {
        return Math.max(0, availableAt.getEpochSecond() - Instant.now().getEpochSecond());
    }
}
