package com.leaguevault.application.handler.match;

import com.leaguevault.application.bus.QueryHandler;
import com.leaguevault.application.query.match.*;
import com.leaguevault.domain.model.Match;
import com.leaguevault.domain.repository.MatchRepository;
import com.leaguevault.infrastructure.config.PublicDashboardConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetPublicStatsHandler
        implements QueryHandler<GetPublicStatsQuery, MatchStats> {

    private final MatchRepository matchRepository;
    private final PublicDashboardConfig config;

    @Override
    @Transactional(readOnly = true)
    public MatchStats handle(GetPublicStatsQuery query) {
        config.assertWhitelisted(query.accountId());

        List<Match> all = matchRepository.findByAccountIdOrderByPlayedAtDesc(
                query.accountId(), 200
        );
        return MatchHandlers.buildStatsStatic(all);
    }
}

