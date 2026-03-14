package com.leaguevault.infrastructure.riot.sync;

import com.leaguevault.domain.model.Match;
import com.leaguevault.domain.model.RankInfo;
import com.leaguevault.domain.model.RankSnapshot;
import com.leaguevault.domain.repository.MatchRepository;
import com.leaguevault.domain.repository.RankSnapshotRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

/**
 * Verwaltet Rank-Snapshots und berechnet LP-Deltas für Matches.
 *
 * Ablauf:
 *   1. Bei jedem Rank-Refresh → saveSnapshot() aufrufen
 *   2. Nach Match-Sync → assignLpToMatches() aufrufen
 *      → ordnet jedem Ranked-Match den LP-Wert "davor/danach" zu
 *         indem die zeitlich nächsten Snapshots gefunden werden
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class RankSnapshotService {

    private final RankSnapshotRepository snapshotRepository;
    private final MatchRepository        matchRepository;

    // ── Snapshot speichern ────────────────────────────────────────────────────

    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public RankSnapshot saveSnapshot(UUID accountId, RankInfo rankInfo) {
        if (rankInfo == null || "UNRANKED".equalsIgnoreCase(rankInfo.getTier())) {
            return null; // Kein Snapshot für unranked Accounts
        }

        RankSnapshot snapshot = RankSnapshot.builder()
                .id(UUID.randomUUID())
                .accountId(accountId)
                .tier(rankInfo.getTier())
                .division(rankInfo.getDivision())
                .lp(rankInfo.getLeaguePoints())
                .wins(rankInfo.getWins())
                .losses(rankInfo.getLosses())
                .recordedAt(Instant.now())
                .build();

        RankSnapshot saved = snapshotRepository.save(snapshot);
        log.debug("Snapshot gespeichert: account={} rank={} LP={}",
                accountId, rankInfo.getFullRank(), rankInfo.getLeaguePoints());

        // Direkt LP für noch nicht zugewiesene Matches berechnen
        assignLpToMatches(accountId);

        return saved;
    }

    // ── LP-Zuweisung ──────────────────────────────────────────────────────────

    /**
     * Ordnet Ranked-Matches ohne LP-Zuweisung den passenden Snapshots zu.
     *
     * Strategie: Zwei aufeinanderfolgende Snapshots "umrahmen" ein Match.
     *   snapshot[i].recordedAt < match.playedAt < snapshot[i+1].recordedAt
     *   → lpBefore = snapshot[i].absoluteLp
     *   → lpAfter  = snapshot[i+1].absoluteLp
     *   → lpChange = lpAfter - lpBefore
     *
     * Ist kein "vorher"-Snapshot vorhanden, wird der erste verfügbare
     * Snapshot als Basis genommen (Schätzung).
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public void assignLpToMatches(UUID accountId) {
        List<Match> unassigned = matchRepository.findRankedWithoutLpByAccountId(accountId);
        if (unassigned.isEmpty()) return;

        List<RankSnapshot> snapshots =
                snapshotRepository.findByAccountIdOrderByRecordedAtAsc(accountId);
        if (snapshots.size() < 2) return; // Brauchen mindestens 2 Snapshots für Delta

        int assigned = 0;
        for (Match match : unassigned) {
            LpWindow window = findWindowForMatch(match.getPlayedAt(), snapshots);
            if (window == null) continue;

            int before = window.before().getAbsoluteLp();
            int after  = window.after().getAbsoluteLp();
            int change = after - before;

            matchRepository.updateLp(match.getId(), before, after, change);
            assigned++;

            log.debug("LP zugewiesen: match={} change={} ({} → {})",
                    match.getRiotMatchId(), change, before, after);
        }

        if (assigned > 0) {
            log.info("LP-Zuweisung: {} Matches für account={}", assigned, accountId);
        }
    }

    // ── Hilfsmethoden ─────────────────────────────────────────────────────────

    private LpWindow findWindowForMatch(Instant playedAt, List<RankSnapshot> snapshots) {
        // Finde den letzten Snapshot VOR dem Match
        RankSnapshot before = null;
        RankSnapshot after  = null;

        for (RankSnapshot snapshot : snapshots) {
            if (snapshot.getRecordedAt().isBefore(playedAt)) {
                before = snapshot;
            } else {
                after = snapshot;
                break;
            }
        }

        if (before == null || after == null) return null;
        return new LpWindow(before, after);
    }

    private record LpWindow(RankSnapshot before, RankSnapshot after) {}
}