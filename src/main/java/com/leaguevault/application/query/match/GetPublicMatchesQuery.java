package com.leaguevault.application.query.match;

import com.leaguevault.application.bus.Query;
import com.leaguevault.domain.model.Match;

import java.util.*;

public record GetPublicMatchesQuery(
        UUID accountId,
        int  limit
) implements Query<List<Match>> {}