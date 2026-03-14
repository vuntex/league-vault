package com.leaguevault.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

/**
 * Zeitpunkt-Snapshot des Ranks eines Accounts.
 * Wird bei jedem Rank-Refresh gespeichert und dient als
 * Basis für den LP-Verlauf und die Match-LP-Zuordnung.
 */
@Getter
@Builder
public class RankSnapshot {

    private final UUID    id;
    private final UUID    accountId;

    private final String  tier;       // IRON / BRONZE / ... / CHALLENGER
    private final String  division;   // I / II / III / IV (leer bei Master+)
    private final int     lp;

    private final int     wins;
    private final int     losses;

    private final Instant recordedAt;

    /** Absoluter LP-Wert für Kurvendarstellung (z.B. Gold II 45 LP → 645) */
    public int getAbsoluteLp() {
        int base = tierBase(tier);
        int divisionBonus = divisionBonus(division);
        return base + divisionBonus + lp;
    }

    private static int tierBase(String tier) {
        if (tier == null) return 0;
        return switch (tier.toUpperCase()) {
            case "IRON"        -> 0;
            case "BRONZE"      -> 400;
            case "SILVER"      -> 800;
            case "GOLD"        -> 1200;
            case "PLATINUM"    -> 1600;
            case "EMERALD"     -> 2000;
            case "DIAMOND"     -> 2400;
            case "MASTER"      -> 2800;
            case "GRANDMASTER" -> 2900;
            case "CHALLENGER"  -> 3000;
            default            -> 0;
        };
    }

    private static int divisionBonus(String division) {
        if (division == null) return 0;
        return switch (division.toUpperCase()) {
            case "IV"  -> 0;
            case "III" -> 100;
            case "II"  -> 200;
            case "I"   -> 300;
            default    -> 0;
        };
    }
}