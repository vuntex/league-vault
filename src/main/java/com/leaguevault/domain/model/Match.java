package com.leaguevault.domain.model;

import lombok.Builder;
import lombok.Getter;
import lombok.With;

import java.time.Instant;
import java.util.UUID;

/**
 * Domain-Modell für ein einzelnes gespeichertes Match.
 * Enthält nur die Felder die wir für Stats + Daily Recap brauchen —
 * kein komplettes Riot-Match-Objekt (~200 Felder).
 */
@Getter
@Builder
@With
public class Match {

    private final UUID    id;
    private final UUID    accountId;

    // ── Riot-Identifikation ───────────────────────────────────────────────────
    private final String  riotMatchId;   // z.B. "EUW1_7234567890"
    private final int     queueId;       // 420 = Ranked Solo, 440 = Flex, 450 = ARAM

    // ── Spielergebnis ─────────────────────────────────────────────────────────
    private final boolean win;
    private final boolean remake;        // gameDuration < 210s → gilt nicht für Stats
    private final String  champion;
    private final String  position;      // TOP / JUNGLE / MIDDLE / BOTTOM / UTILITY

    // ── KDA ───────────────────────────────────────────────────────────────────
    private final int     kills;
    private final int     deaths;
    private final int     assists;

    // ── Weitere Stats ─────────────────────────────────────────────────────────
    private final int     damageDealt;
    private final int     visionScore;
    private final int     goldEarned;
    private final int     csTotal;       // totalMinionsKilled + neutralMinionsKilled
    private final int     durationSeconds;

    // ── LP-Tracking ───────────────────────────────────────────────────────────
    // Werden beim Rank-Snapshot-Abgleich befüllt, nicht direkt von Riot
    private final Integer lpBefore;     // null bis Snapshot zugeordnet wurde
    private final Integer lpAfter;
    private final Integer lpChange;     // positiv = Gewinn, negativ = Verlust

    // ── Timestamps ────────────────────────────────────────────────────────────
    private final Instant playedAt;
    private final Instant createdAt;

    // ── Berechnete Felder ─────────────────────────────────────────────────────

    public double getKda() {
        if (deaths == 0) return (kills + assists);
        return Math.round(((double)(kills + assists) / deaths) * 100.0) / 100.0;
    }

    public double getCsPerMinute() {
        if (durationSeconds == 0) return 0;
        return Math.round(((double) csTotal / durationSeconds * 60) * 10.0) / 10.0;
    }

    public boolean isRanked() {
        return queueId == 420 || queueId == 440;
    }
}