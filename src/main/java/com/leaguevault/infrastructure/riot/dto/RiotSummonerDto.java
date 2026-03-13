package com.leaguevault.infrastructure.riot.dto;

public record RiotSummonerDto(
        String id,              // encryptedSummonerId
        String accountId,
        String puuid,
        String name,
        int profileIconId,
        long revisionDate,
        int summonerLevel
) {}