package com.leaguevault.presentation.rest.controller;

import com.leaguevault.application.bus.CommandBus;
import com.leaguevault.application.bus.QueryBus;
import com.leaguevault.application.command.match.SyncMatchesCommand;
import com.leaguevault.application.query.match.*;
import com.leaguevault.domain.model.Match;
import com.leaguevault.domain.model.RankSnapshot;
import com.leaguevault.infrastructure.security.CurrentUser;
import com.leaguevault.presentation.rest.dto.response.match.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Endpoints:
 *   POST /api/v1/accounts/{id}/matches/sync    → manueller Sync (HIGH-Prio)
 *   GET  /api/v1/accounts/{id}/matches         → letzte N Matches
 *   GET  /api/v1/accounts/{id}/matches/recap   → Daily Recap
 *   GET  /api/v1/accounts/{id}/matches/stats   → Gesamt-Statistiken
 *   GET  /api/v1/accounts/{id}/matches/lp      → LP-Verlauf für Chart
 */
@RestController
@RequestMapping("/api/v1/accounts/{accountId}/matches")
@RequiredArgsConstructor
public class MatchController {

    private final CommandBus commandBus;
    private final QueryBus   queryBus;

    // ── POST /sync ────────────────────────────────────────────────────────────

    @PostMapping("/sync")
    public ResponseEntity<SyncResponse> syncMatches(
            @PathVariable UUID accountId,
            @AuthenticationPrincipal CurrentUser currentUser
    ) {
        int newMatches = commandBus.dispatch(
                new SyncMatchesCommand(accountId, currentUser.id())
        );
        return ResponseEntity.ok(new SyncResponse(newMatches));
    }

    // ── GET / ─────────────────────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<List<MatchResponse>> getRecentMatches(
            @PathVariable UUID accountId,
            @RequestParam(defaultValue = "20") int limit,
            @AuthenticationPrincipal CurrentUser currentUser
    ) {
        List<Match> matches = queryBus.dispatch(
                new GetRecentMatchesQuery(accountId, currentUser.id(), limit)
        );
        return ResponseEntity.ok(
                matches.stream().map(MatchResponse::from).toList()
        );
    }

    // ── GET /recap ────────────────────────────────────────────────────────────

    @GetMapping("/recap")
    public ResponseEntity<DailyRecapResponse> getDailyRecap(
            @PathVariable UUID accountId,
            @AuthenticationPrincipal CurrentUser currentUser
    ) {
        DailyRecap recap = queryBus.dispatch(
                new GetDailyRecapQuery(accountId, currentUser.id())
        );
        return ResponseEntity.ok(DailyRecapResponse.from(recap));
    }

    // ── GET /stats ────────────────────────────────────────────────────────────

    @GetMapping("/stats")
    public ResponseEntity<MatchStatsResponse> getStats(
            @PathVariable UUID accountId,
            @AuthenticationPrincipal CurrentUser currentUser
    ) {
        MatchStats stats = queryBus.dispatch(
                new GetMatchStatsQuery(accountId, currentUser.id())
        );
        return ResponseEntity.ok(MatchStatsResponse.from(stats));
    }

    // ── GET /lp ───────────────────────────────────────────────────────────────

    @GetMapping("/lp")
    public ResponseEntity<List<LpSnapshotResponse>> getLpHistory(
            @PathVariable UUID accountId,
            @AuthenticationPrincipal CurrentUser currentUser
    ) {
        List<RankSnapshot> snapshots = queryBus.dispatch(
                new GetLpHistoryQuery(accountId, currentUser.id())
        );
        return ResponseEntity.ok(
                snapshots.stream().map(LpSnapshotResponse::from).toList()
        );
    }
}