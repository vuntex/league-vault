package com.leaguevault.application.query.match;

import com.leaguevault.domain.model.Match;

public record DailyRecap(
        String  accountDisplayName,
        int     gamesPlayed,
        int     wins,
        int     losses,
        int     remakes,
        int     lpChange,           // Netto-LP heute (null wenn keine LP-Daten)
        double  avgKda,
        String  mostPlayedChampion,
        String  bestChampion,       // Champion mit bestem KDA heute
        Match bestGame,
        Match   worstGame,
        int     currentWinStreak,
        int     currentLossStreak
) {
    public boolean hasGames() { return gamesPlayed > 0; }
}
