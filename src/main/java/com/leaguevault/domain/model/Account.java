package com.leaguevault.domain.model;

import lombok.Builder;
import lombok.Getter;
import lombok.With;

import java.time.Instant;
import java.util.Set;
import java.util.UUID;

/**
 * Reine Domain-Klasse – kein JPA, kein Framework.
 * Wird über MapStruct von/zu JPA-Entities gemappt.
 */
@Getter
@Builder
@With
public class Account {

    private final UUID id;
    private final UUID userId;

    // Riot Identity
    private final String summonerName;
    private final String tagLine;
    private final String region;
    private final String puuid;
    private final String summonerId;

    // Credentials
    private final String encryptedPassword;

    // Rank (gecacht)
    private final RankInfo rankInfo;
    private final int summonerLevel;
    private final int profileIconId;
    private final Instant rankLastUpdated;

    // Skins
    private final Set<UUID> skinIds;

    private final Instant createdAt;
    private final Instant updatedAt;

    public String getDisplayName() {
        return summonerName + "#" + tagLine;
    }

    public boolean isRankStale(int maxAgeMinutes) {
        if (rankLastUpdated == null) return true;
        return rankLastUpdated.isBefore(Instant.now().minusSeconds(maxAgeMinutes * 60L));
    }
}
