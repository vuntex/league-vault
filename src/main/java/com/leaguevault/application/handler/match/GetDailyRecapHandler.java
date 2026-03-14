package com.leaguevault.application.handler.match;

import com.leaguevault.application.bus.*;
import com.leaguevault.application.query.match.*;
import com.leaguevault.domain.model.*;
import com.leaguevault.domain.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.*;
import java.time.temporal.ChronoUnit;
import java.util.*;
import java.util.stream.Collectors;

@Component
@RequiredArgsConstructor
public class GetDailyRecapHandler
        implements QueryHandler<GetDailyRecapQuery, DailyRecap> {

    private final MatchRepository   matchRepository;
    private final AccountRepository accountRepository;

    @Override
    @Transactional(readOnly = true)
    public DailyRecap handle(GetDailyRecapQuery query) {
        Account account = accountRepository.findById(query.accountId())
                .filter(a -> a.getUserId().equals(query.userId()))
                .orElseThrow(() -> new AccessDeniedException("Kein Zugriff"));

        // Heute 00:00 UTC bis jetzt
        Instant startOfDay = Instant.now()
                .atZone(ZoneOffset.UTC)
                .truncatedTo(ChronoUnit.DAYS)
                .toInstant();

        List<Match> todayMatches = matchRepository.findByAccountIdAndPlayedAtBetween(
                query.accountId(), startOfDay, Instant.now()
        );

        // Alle Matches für Streak-Berechnung (neueste zuerst)
        List<Match> allMatches = matchRepository
                .findByAccountIdOrderByPlayedAtDesc(query.accountId(), 30);

        return MatchHandlers.buildRecapStatic(account.getDisplayName(), todayMatches, allMatches);
    }
}

