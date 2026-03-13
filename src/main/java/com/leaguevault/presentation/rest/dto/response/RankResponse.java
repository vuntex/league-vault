package com.leaguevault.presentation.rest.dto.response;

import com.leaguevault.domain.model.Account;

public record RankResponse(
        String tier,
        String division,
        int leaguePoints,
        int wins,
        int losses,
        int winrate,
        String fullRank
) {
    public static RankResponse from(Account account) {
        var rank = account.getRankInfo();
        return new RankResponse(
                rank.getTier(),
                rank.getDivision(),
                rank.getLeaguePoints(),
                rank.getWins(),
                rank.getLosses(),
                rank.getWinrate(),
                rank.getFullRank()
        );
    }
}
