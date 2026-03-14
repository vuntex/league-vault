package com.leaguevault.infrastructure.persistence.repository;

import com.leaguevault.infrastructure.persistence.entity.MatchEntity;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.*;

public interface JpaMatchRepository extends JpaRepository<MatchEntity, UUID> {
    boolean existsByRiotMatchId(String riotMatchId);

    @Query("SELECT m FROM MatchEntity m WHERE m.accountId = :accountId ORDER BY m.playedAt DESC LIMIT :limit")
    List<MatchEntity> findTopByAccountId(
            @Param("accountId") UUID accountId,
            @Param("limit") int limit
    );

    List<MatchEntity> findByAccountIdAndPlayedAtBetween(
            UUID accountId, Instant from, Instant to
    );

    @Query("SELECT m FROM MatchEntity m WHERE m.accountId = :accountId ORDER BY m.playedAt DESC LIMIT 1")
    Optional<MatchEntity> findLatestByAccountId(@Param("accountId") UUID accountId);

    @Query("""
            SELECT m FROM MatchEntity m
            WHERE m.accountId = :accountId
            AND m.queueId IN (420, 440)
            AND m.lpBefore IS NULL
            AND m.remake = false
            ORDER BY m.playedAt ASC
            """)
    List<MatchEntity> findRankedWithoutLp(@Param("accountId") UUID accountId);

    @Modifying
    @Query("UPDATE MatchEntity m SET m.lpBefore = :before, m.lpAfter = :after, m.lpChange = :change WHERE m.id = :id")
    void updateLp(
            @Param("id") UUID id,
            @Param("before") int lpBefore,
            @Param("after") int lpAfter,
            @Param("change") int lpChange
    );
}
