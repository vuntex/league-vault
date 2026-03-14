package com.leaguevault.infrastructure.persistence.repository;

import com.leaguevault.infrastructure.persistence.entity.RankSnapshotEntity;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface JpaRankSnapshotRepository extends JpaRepository<RankSnapshotEntity, UUID> {
    List<RankSnapshotEntity> findByAccountIdOrderByRecordedAtAsc(UUID accountId);

    @Query("SELECT r FROM RankSnapshotEntity r WHERE r.accountId = :accountId ORDER BY r.recordedAt DESC LIMIT :limit")
    List<RankSnapshotEntity> findLatestByAccountId(
            @Param("accountId") UUID accountId,
            @Param("limit") int limit
    );
}
