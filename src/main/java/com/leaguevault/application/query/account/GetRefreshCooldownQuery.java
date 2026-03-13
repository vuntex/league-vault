package com.leaguevault.application.query.account;

import com.leaguevault.application.bus.Query;

import java.util.UUID;

public record GetRefreshCooldownQuery(
        UUID accountId,
        UUID userId
) implements Query<RefreshCooldownStatus> {}