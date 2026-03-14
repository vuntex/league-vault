package com.leaguevault.application.query.match;

import com.leaguevault.application.bus.Query;

import java.util.UUID;

public record GetDailyRecapQuery(
        UUID accountId,
        UUID userId
) implements Query<DailyRecap> {}
