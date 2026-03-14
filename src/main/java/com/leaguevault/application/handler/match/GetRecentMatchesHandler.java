package com.leaguevault.application.handler.match;

import com.leaguevault.application.bus.*;
import com.leaguevault.application.query.match.GetRecentMatchesQuery;
import com.leaguevault.domain.model.*;
import com.leaguevault.domain.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Component
@RequiredArgsConstructor
public class GetRecentMatchesHandler
        implements QueryHandler<GetRecentMatchesQuery, List<Match>> {

    private final MatchRepository matchRepository;
    private final AccountRepository accountRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Match> handle(GetRecentMatchesQuery query) {
        verifyAccess(query.accountId(), query.userId());
        int limit = Math.min(query.limit(), 50);
        return matchRepository.findByAccountIdOrderByPlayedAtDesc(query.accountId(), limit);
    }

    private void verifyAccess(UUID accountId, UUID userId) {
        accountRepository.findById(accountId)
                .filter(a -> a.getUserId().equals(userId))
                .orElseThrow(() -> new AccessDeniedException("Kein Zugriff"));
    }
}
