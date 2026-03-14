package com.leaguevault.infrastructure.persistence.repository;

import com.leaguevault.domain.model.RankSnapshot;
import com.leaguevault.domain.repository.RankSnapshotRepository;
import com.leaguevault.infrastructure.persistence.mapper.PersistenceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.*;

@Repository
@RequiredArgsConstructor
public class RankSnapshotRepositoryImpl implements RankSnapshotRepository {

    private final JpaRankSnapshotRepository jpa;
    private final PersistenceMapper mapper;

    @Override
    public RankSnapshot save(RankSnapshot snapshot) {
        return mapper.toDomain(jpa.save(mapper.toEntity(snapshot)));
    }

    @Override
    public List<RankSnapshot> findByAccountIdOrderByRecordedAtAsc(UUID accountId) {
        return jpa.findByAccountIdOrderByRecordedAtAsc(accountId).stream().map(mapper::toDomain).toList();
    }

    @Override
    public List<RankSnapshot> findLatestByAccountId(UUID accountId, int limit) {
        return jpa.findLatestByAccountId(accountId, limit).stream().map(mapper::toDomain).toList();
    }
}
