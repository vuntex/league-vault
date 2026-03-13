package com.leaguevault.domain.model;

import lombok.Builder;
import lombok.Getter;

/**
 * Value Object für Rang-Informationen.
 */
@Getter
@Builder
public class RankInfo {

    private final String tier;       // IRON, BRONZE, ... CHALLENGER
    private final String division;   // I, II, III, IV (null bei Master+)
    private final int leaguePoints;
    private final int wins;
    private final int losses;

    public int getWinrate() {
        int total = wins + losses;
        if (total == 0) return 0;
        return (int) Math.round((wins / (double) total) * 100);
    }

    public String getFullRank() {
        if (division == null || division.isBlank()) return tier;
        return tier + " " + division;
    }
}
