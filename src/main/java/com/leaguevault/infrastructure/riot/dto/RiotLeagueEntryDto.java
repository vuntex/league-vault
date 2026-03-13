package com.leaguevault.infrastructure.riot.dto;

public record RiotLeagueEntryDto(
        String leagueId,
        String summonerId,
        String queueType,       // RANKED_SOLO_5x5, RANKED_FLEX_SR
        String tier,            // IRON, BRONZE, ... CHALLENGER
        String rank,            // I, II, III, IV
        int leaguePoints,
        int wins,
        int losses,
        boolean hotStreak,
        boolean veteran,
        boolean freshBlood,
        boolean inactive
) {}