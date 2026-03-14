package com.leaguevault.presentation.rest.controller;

import com.leaguevault.application.bus.QueryBus;
import com.leaguevault.application.query.match.*;
import com.leaguevault.domain.model.RankSnapshot;
import com.leaguevault.domain.repository.AccountRepository;
import com.leaguevault.infrastructure.config.PublicDashboardConfig;
import com.leaguevault.presentation.rest.dto.response.AccountResponse;
import com.leaguevault.presentation.rest.dto.response.match.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

/**
 * Öffentliche Dashboard-Endpoints — kein JWT nötig.
 *
 * Endpoints:
 *   GET /api/v1/public/dashboard              → Liste der öffentlichen Accounts
 *   GET /api/v1/public/accounts/{id}/matches  → letzte Matches
 *   GET /api/v1/public/accounts/{id}/recap    → Daily Recap
 *   GET /api/v1/public/accounts/{id}/stats    → Gesamt-Statistiken
 *   GET /api/v1/public/accounts/{id}/lp       → LP-Verlauf
 */
@RestController
@RequestMapping("/api/v1/public")
@RequiredArgsConstructor
public class PublicDashboardController {

    private final QueryBus              queryBus;
    private final AccountRepository     accountRepository;
    private final PublicDashboardConfig config;

    // ── GET /dashboard ────────────────────────────────────────────────────────
    // Gibt alle freigegebenen Accounts zurück (Basis-Info + Rank)

    @GetMapping("/dashboard")
    public ResponseEntity<List<AccountResponse>> getDashboard() {
        List<AccountResponse> accounts = config.getResolvedIds().stream()
                .map(accountRepository::findById)
                .filter(java.util.Optional::isPresent)
                .map(opt -> AccountResponse.from(opt.get()))
                .toList();

        return ResponseEntity.ok(accounts);
    }

    // ── GET /accounts/{id}/matches ────────────────────────────────────────────

    @GetMapping("/accounts/{id}/matches")
    public ResponseEntity<List<MatchResponse>> getMatches(
            @PathVariable UUID id,
            @RequestParam(defaultValue = "20") int limit
    ) {
        var matches = queryBus.dispatch(new GetPublicMatchesQuery(id, limit));
        return ResponseEntity.ok(
                matches.stream().map(MatchResponse::from).toList()
        );
    }

    // ── GET /accounts/{id}/recap ──────────────────────────────────────────────

    @GetMapping("/accounts/{id}/recap")
    public ResponseEntity<DailyRecapResponse> getRecap(@PathVariable UUID id) {
        var recap = queryBus.dispatch(new GetPublicRecapQuery(id));
        return ResponseEntity.ok(DailyRecapResponse.from(recap));
    }

    // ── GET /accounts/{id}/stats ──────────────────────────────────────────────

    @GetMapping("/accounts/{id}/stats")
    public ResponseEntity<MatchStatsResponse> getStats(@PathVariable UUID id) {
        var stats = queryBus.dispatch(new GetPublicStatsQuery(id));
        return ResponseEntity.ok(MatchStatsResponse.from(stats));
    }

    // ── GET /accounts/{id}/lp ─────────────────────────────────────────────────

    @GetMapping("/accounts/{id}/lp")
    public ResponseEntity<List<LpSnapshotResponse>> getLpHistory(@PathVariable UUID id) {
        List<RankSnapshot> snapshots = queryBus.dispatch(new GetPublicLpHistoryQuery(id));
        return ResponseEntity.ok(
                snapshots.stream().map(LpSnapshotResponse::from).toList()
        );
    }
}