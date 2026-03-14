package com.leaguevault.application.query.match;

import com.leaguevault.application.bus.Query;
import com.leaguevault.domain.model.Match;

import java.util.*;

public record GetRecentMatchesQuery(
        UUID accountId,
        UUID userId,
        int limit      // max. 50
) implements Query<List<Match>> {
}
