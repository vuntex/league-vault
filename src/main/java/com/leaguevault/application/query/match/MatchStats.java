package com.leaguevault.application.query.match;

public record MatchStats(
        int    totalGames,
        int    wins,
        int    losses,
        double winrate,
        double avgKda,
        double avgDamage,
        double avgCsPerMin,
        int    avgVisionScore,
        String mostPlayedChampion,
        int    mostPlayedGames,
        double mostPlayedWinrate,
        int    longestWinStreak,
        int    longestLossStreak
) {}
