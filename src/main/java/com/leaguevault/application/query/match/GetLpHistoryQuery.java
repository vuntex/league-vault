package com.leaguevault.application.query.match;

import com.leaguevault.application.bus.Query;
import com.leaguevault.domain.model.RankSnapshot;

import java.util.*;

public record GetLpHistoryQuery(
        UUID accountId,
        UUID userId
) implements Query<List<RankSnapshot>> {}
