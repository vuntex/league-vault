package com.leaguevault.application.handler.match;

import com.leaguevault.application.bus.*;
import com.leaguevault.application.query.match.*;
import com.leaguevault.domain.model.*;
import com.leaguevault.domain.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Component
@RequiredArgsConstructor
public class GetMatchStatsHandler
        implements QueryHandler<GetMatchStatsQuery, MatchStats> {

    private final MatchRepository   matchRepository;
    private final AccountRepository accountRepository;

    @Override
    @Transactional(readOnly = true)
    public MatchStats handle(GetMatchStatsQuery query) {
        accountRepository.findById(query.accountId())
                .filter(a -> a.getUserId().equals(query.userId()))
                .orElseThrow(() -> new AccessDeniedException("Kein Zugriff"));

        List<Match> all = matchRepository
                .findByAccountIdOrderByPlayedAtDesc(query.accountId(), 200);

        return MatchHandlers.buildStatsStatic(all);
    }
}
