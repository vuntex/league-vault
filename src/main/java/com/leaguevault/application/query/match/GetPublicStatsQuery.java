package com.leaguevault.application.query.match;

import com.leaguevault.application.bus.Query;

import java.util.UUID;

public record GetPublicStatsQuery(
        UUID accountId
) implements Query<MatchStats> {}