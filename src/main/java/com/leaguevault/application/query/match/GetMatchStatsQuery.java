package com.leaguevault.application.query.match;

import com.leaguevault.application.bus.Query;

import java.util.UUID;

public record GetMatchStatsQuery(
        UUID accountId,
        UUID userId
) implements Query<MatchStats> {}
