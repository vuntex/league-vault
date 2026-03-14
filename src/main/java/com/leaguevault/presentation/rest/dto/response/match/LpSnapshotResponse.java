package com.leaguevault.presentation.rest.dto.response.match;

import com.leaguevault.domain.model.RankSnapshot;

import java.time.Instant;

public record LpSnapshotResponse(
        String tier,
        String division,
        int lp,
        int absoluteLp,   // für Y-Achse im Chart
        int wins,
        int losses,
        Instant recordedAt
) {
    public static LpSnapshotResponse from(RankSnapshot s) {
        return new LpSnapshotResponse(
                s.getTier(), s.getDivision(), s.getLp(),
                s.getAbsoluteLp(),
                s.getWins(), s.getLosses(),
                s.getRecordedAt()
        );
    }
}
