package com.leaguevault.presentation.rest.dto.response.match;

import com.leaguevault.domain.model.Match;

import java.time.Instant;
import java.util.UUID;

public record MatchResponse(
        UUID id,
        String riotMatchId,
        int queueId,
        boolean win,
        boolean remake,
        String champion,
        String position,
        int kills,
        int deaths,
        int assists,
        double kda,
        int damageDealt,
        int visionScore,
        int goldEarned,
        int csTotal,
        double csPerMinute,
        int durationSeconds,
        Integer lpBefore,
        Integer lpAfter,
        Integer lpChange,
        Instant playedAt
) {
    public static MatchResponse from(Match m) {
        return new MatchResponse(
                m.getId(), m.getRiotMatchId(), m.getQueueId(),
                m.isWin(), m.isRemake(),
                m.getChampion(), m.getPosition(),
                m.getKills(), m.getDeaths(), m.getAssists(),
                m.getKda(),
                m.getDamageDealt(), m.getVisionScore(),
                m.getGoldEarned(), m.getCsTotal(), m.getCsPerMinute(),
                m.getDurationSeconds(),
                m.getLpBefore(), m.getLpAfter(), m.getLpChange(),
                m.getPlayedAt()
        );
    }
}
