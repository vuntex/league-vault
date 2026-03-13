package com.leaguevault.application.query.account;

import com.leaguevault.application.bus.Query;
import com.leaguevault.domain.model.Account;

import java.util.UUID;

public record GetAccountByIdQuery(
        UUID accountId,
        UUID userId
) implements Query<Account> {}
