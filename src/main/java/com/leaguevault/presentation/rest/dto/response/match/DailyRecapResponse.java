package com.leaguevault.presentation.rest.dto.response.match;

import com.leaguevault.application.query.match.DailyRecap;

public record DailyRecapResponse(
        String accountDisplayName,
        int gamesPlayed,
        int wins,
        int losses,
        int remakes,
        int lpChange,
        double avgKda,
        String mostPlayedChampion,
        String bestChampion,
        MatchResponse bestGame,
        MatchResponse worstGame,
        int currentWinStreak,
        int currentLossStreak
) {
    public static DailyRecapResponse from(DailyRecap r) {
        return new DailyRecapResponse(
                r.accountDisplayName(),
                r.gamesPlayed(), r.wins(), r.losses(), r.remakes(),
                r.lpChange(), r.avgKda(),
                r.mostPlayedChampion(), r.bestChampion(),
                r.bestGame() != null ? MatchResponse.from(r.bestGame()) : null,
                r.worstGame() != null ? MatchResponse.from(r.worstGame()) : null,
                r.currentWinStreak(), r.currentLossStreak()
        );
    }
}
