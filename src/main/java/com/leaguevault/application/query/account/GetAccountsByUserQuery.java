package com.leaguevault.application.query.account;

import com.leaguevault.application.bus.Query;
import com.leaguevault.domain.model.Account;

import java.util.*;

public record GetAccountsByUserQuery(
        UUID userId
) implements Query<List<Account>> {}
