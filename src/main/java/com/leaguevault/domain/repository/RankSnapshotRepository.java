package com.leaguevault.domain.repository;

import com.leaguevault.domain.model.RankSnapshot;

import java.util.List;
import java.util.UUID;

public interface RankSnapshotRepository {

    RankSnapshot save(RankSnapshot snapshot);

    /** Alle Snapshots eines Accounts, älteste zuerst — für LP-Kurve. */
    List<RankSnapshot> findByAccountIdOrderByRecordedAtAsc(UUID accountId);

    /** Letzten N Snapshots, neueste zuerst — für LP-Delta-Berechnung. */
    List<RankSnapshot> findLatestByAccountId(UUID accountId, int limit);
}