package com.leaguevault.domain.repository;

import com.leaguevault.domain.model.Match;

import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MatchRepository {

    Match save(Match match);

    Optional<Match> findById(UUID id);

    /** Prüft ob ein Riot-Match schon gespeichert ist (Deduplizierung). */
    boolean existsByRiotMatchId(String riotMatchId);

    /** Alle Matches eines Accounts, neueste zuerst. */
    List<Match> findByAccountIdOrderByPlayedAtDesc(UUID accountId, int limit);

    /** Matches in einem Zeitraum — für Daily Recap. */
    List<Match> findByAccountIdAndPlayedAtBetween(UUID accountId, Instant from, Instant to);

    /** Neuestes Match eines Accounts — für Sync-Startpunkt. */
    Optional<Match> findLatestByAccountId(UUID accountId);

    /** Alle Ranked-Matches ohne LP-Zuweisung — für nachträglichen Snapshot-Abgleich. */
    List<Match> findRankedWithoutLpByAccountId(UUID accountId);

    void updateLp(UUID matchId, int lpBefore, int lpAfter, int lpChange);
}