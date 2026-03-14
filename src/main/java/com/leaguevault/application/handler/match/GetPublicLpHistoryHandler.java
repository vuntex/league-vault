package com.leaguevault.application.handler.match;

import com.leaguevault.application.bus.QueryHandler;
import com.leaguevault.application.query.match.GetPublicLpHistoryQuery;
import com.leaguevault.domain.model.RankSnapshot;
import com.leaguevault.domain.repository.RankSnapshotRepository;
import com.leaguevault.infrastructure.config.PublicDashboardConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetPublicLpHistoryHandler
        implements QueryHandler<GetPublicLpHistoryQuery, List<RankSnapshot>> {

    private final RankSnapshotRepository snapshotRepository;
    private final PublicDashboardConfig config;

    @Override
    @Transactional(readOnly = true)
    public List<RankSnapshot> handle(GetPublicLpHistoryQuery query) {
        config.assertWhitelisted(query.accountId());
        return snapshotRepository.findByAccountIdOrderByRecordedAtAsc(query.accountId());
    }
}
