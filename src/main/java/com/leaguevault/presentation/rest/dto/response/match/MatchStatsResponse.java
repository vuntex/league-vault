package com.leaguevault.presentation.rest.dto.response.match;

import com.leaguevault.application.query.match.MatchStats;

public record MatchStatsResponse(
        int totalGames,
        int wins,
        int losses,
        double winrate,
        double avgKda,
        double avgDamage,
        double avgCsPerMin,
        int avgVisionScore,
        String mostPlayedChampion,
        int mostPlayedGames,
        double mostPlayedWinrate,
        int longestWinStreak,
        int longestLossStreak
) {
    public static MatchStatsResponse from(MatchStats s) {
        return new MatchStatsResponse(
                s.totalGames(), s.wins(), s.losses(), s.winrate(),
                s.avgKda(), s.avgDamage(), s.avgCsPerMin(), s.avgVisionScore(),
                s.mostPlayedChampion(), s.mostPlayedGames(), s.mostPlayedWinrate(),
                s.longestWinStreak(), s.longestLossStreak()
        );
    }
}
