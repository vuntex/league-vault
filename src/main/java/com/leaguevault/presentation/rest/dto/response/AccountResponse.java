package com.leaguevault.presentation.rest.dto.response;

import com.leaguevault.domain.model.Account;

import java.time.Instant;
import java.util.*;

public record AccountResponse(
        UUID id,
        String summonerName,
        String tagLine,
        String region,
        String displayName,
        RankResponse rank,
        int summonerLevel,
        int profileIconId,
        Set<UUID> skinIds,
        Instant rankLastUpdated,
        Instant createdAt
) {
    public static AccountResponse from(Account account) {
        return new AccountResponse(
                account.getId(),
                account.getSummonerName(),
                account.getTagLine(),
                account.getRegion(),
                account.getDisplayName(),
                account.getRankInfo() != null
                        ? RankResponse.from(account)
                        : null,
                account.getSummonerLevel(),
                account.getProfileIconId(),
                account.getSkinIds(),
                account.getRankLastUpdated(),
                account.getCreatedAt()
        );
    }
}
