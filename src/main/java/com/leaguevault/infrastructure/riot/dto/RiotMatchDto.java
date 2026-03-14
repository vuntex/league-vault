package com.leaguevault.infrastructure.riot.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RiotMatchDto(
        Metadata  metadata,
        MatchInfo info
) {
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Metadata(
            String       matchId,       // "EUW1_7234567890"
            List<String> participants   // PUUIDs aller 10 Spieler
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MatchInfo(
            long              gameStartTimestamp,
            long              gameDuration,      // in Sekunden (match-v5)
            int               queueId,
            List<Participant> participants
    ) {}

    @JsonIgnoreProperties(ignoreUnknown = true)
    public record Participant(
            String  puuid,
            String  championName,
            String  teamPosition,                // TOP / JUNGLE / MIDDLE / BOTTOM / UTILITY
            boolean win,
            int     kills,
            int     deaths,
            int     assists,
            int     totalDamageDealtToChampions,
            int     visionScore,
            int     goldEarned,
            int     totalMinionsKilled,
            int     neutralMinionsKilled,
            boolean gameEndedInEarlySurrender
    ) {
        public boolean isRemake() {
            return gameEndedInEarlySurrender;
        }

        public int getTotalCs() {
            return totalMinionsKilled + neutralMinionsKilled;
        }
    }
}