package com.leaguevault.application.handler.match;

import com.leaguevault.application.bus.QueryHandler;
import com.leaguevault.application.query.match.GetLpHistoryQuery;
import com.leaguevault.domain.model.RankSnapshot;
import com.leaguevault.domain.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetLpHistoryHandler
        implements QueryHandler<GetLpHistoryQuery, List<RankSnapshot>> {

    private final RankSnapshotRepository snapshotRepository;
    private final AccountRepository accountRepository;

    @Override
    @Transactional(readOnly = true)
    public List<RankSnapshot> handle(GetLpHistoryQuery query) {
        accountRepository.findById(query.accountId())
                .filter(a -> a.getUserId().equals(query.userId()))
                .orElseThrow(() -> new AccessDeniedException("Kein Zugriff"));

        return snapshotRepository.findByAccountIdOrderByRecordedAtAsc(query.accountId());
    }
}
