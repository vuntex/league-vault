package com.leaguevault.application.handler.match;

import com.leaguevault.application.bus.*;
import com.leaguevault.application.query.match.*;
import com.leaguevault.domain.model.*;
import com.leaguevault.domain.repository.*;
import com.leaguevault.infrastructure.config.PublicDashboardConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Component
@RequiredArgsConstructor
public class GetPublicRecapHandler
        implements QueryHandler<GetPublicRecapQuery, DailyRecap> {

    private final MatchRepository       matchRepository;
    private final PublicDashboardConfig config;

    @Override
    @Transactional(readOnly = true)
    public DailyRecap handle(GetPublicRecapQuery query) {
        config.assertWhitelisted(query.accountId());

        Instant startOfDay = Instant.now()
                .atZone(ZoneOffset.UTC)
                .truncatedTo(ChronoUnit.DAYS)
                .toInstant();

        List<Match> today  = matchRepository.findByAccountIdAndPlayedAtBetween(
                query.accountId(), startOfDay, Instant.now()
        );
        List<Match> recent = matchRepository.findByAccountIdOrderByPlayedAtDesc(
                query.accountId(), 30
        );

        // Gleiche Logik wie im privaten Handler — delegieren
        return MatchHandlers.buildRecapStatic(
                query.accountId().toString(), today, recent
        );
    }
}
