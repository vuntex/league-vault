package com.leaguevault.application.handler.match;

import com.leaguevault.application.bus.*;
import com.leaguevault.application.query.match.*;
import com.leaguevault.domain.model.*;
import com.leaguevault.domain.repository.*;
import com.leaguevault.infrastructure.config.PublicDashboardConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
@Component
@RequiredArgsConstructor
public class GetPublicMatchesHandler
        implements QueryHandler<GetPublicMatchesQuery, List<Match>> {

    private final MatchRepository       matchRepository;
    private final PublicDashboardConfig config;

    @Override
    @Transactional(readOnly = true)
    public List<Match> handle(GetPublicMatchesQuery query) {
        config.assertWhitelisted(query.accountId());
        return matchRepository.findByAccountIdOrderByPlayedAtDesc(
                query.accountId(), Math.min(query.limit(), 50)
        );
    }
}
