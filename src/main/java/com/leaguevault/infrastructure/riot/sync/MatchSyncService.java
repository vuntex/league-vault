package com.leaguevault.infrastructure.riot.sync;

import com.leaguevault.domain.model.*;
import com.leaguevault.domain.repository.*;
import com.leaguevault.infrastructure.riot.client.RateLimitedRiotClient;
import com.leaguevault.infrastructure.riot.client.RateLimitedRiotClient.Priority;
import com.leaguevault.infrastructure.riot.dto.RiotMatchDto;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.*;

/**
 * Synchronisiert Matches eines einzelnen Accounts mit der Riot Match-v5 API.
 * <p>
 * Aufgerufen von:
 * - MatchSyncScheduler (täglich 04:00 Uhr, LOW-Priorität)
 * - RefreshAccountRankHandler (bei manuellem Refresh, MEDIUM-Priorität)
 * - MatchController GET (bei Öffnen des Accounts, HIGH-Priorität)
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class MatchSyncService {

    private static final int MAX_IDS_PER_SYNC = 20; // Pro Sync max. 20 neue Matches
    private static final int REMAKE_THRESHOLD_S = 210; // 3:30 min

    private final MatchRepository matchRepository;
    private final AccountRepository accountRepository;
    private final RateLimitedRiotClient riotClient;
    private final RankSnapshotService snapshotService;
    private final MatchSaveHelper matchSaveHelper;

    // ── Haupt-Sync ────────────────────────────────────────────────────────────

    /**
     * Synchronisiert alle neuen Matches eines Accounts seit dem letzten gespeicherten Match.
     *
     * @return Anzahl neu gespeicherter Matches
     */
    // Kein @Transactional hier – die Methode orchestriert nur, jede DB-Operation
    // hat ihre eigene kurze Transaktion (saveMatch, assignLpToMatches).
    public int syncAccount(UUID accountId, Priority priority) {
        Account account = accountRepository.findById(accountId).orElse(null);
        if (account == null || account.getPuuid() == null) {
            log.warn("Account {} hat keine PUUID, überspringe Sync", accountId);
            return 0;
        }

        String routing = RateLimitedRiotClient.routingFor(account.getRegion());
        Long startTime = getStartTimeForSync(accountId);

        log.info("Match-Sync startet: account={} ({}) seit={}",
                account.getDisplayName(), priority, startTime != null
                        ? Instant.ofEpochSecond(startTime) : "Anfang");

        // ── Match-IDs holen ───────────────────────────────────────────────────
        List<String> matchIds = riotClient.getAllMatchIds(
                account.getPuuid(), routing, startTime, MAX_IDS_PER_SYNC, priority
        );

        if (matchIds == null || matchIds.isEmpty()) {
            log.debug("Keine neuen Matches für {}", account.getDisplayName());
            return 0;
        }

        // ── Neue IDs filtern (nicht schon gespeichert) ────────────────────────
        List<String> newIds = matchIds.stream()
                .filter(id -> !matchRepository.existsByRiotMatchId(id))
                .toList();

        log.info("{} neue Matches für {} (von {} gesamt)",
                newIds.size(), account.getDisplayName(), matchIds.size());

        // ── Details laden + speichern (jedes Match in eigener Transaktion) ─────
        int savedCount = 0;
        for (String matchId : newIds) {
            try {
                RiotMatchDto dto = riotClient.getMatch(matchId, routing, priority);
                Match match = buildMatch(dto, accountId, account.getPuuid());
                if (match != null && matchSaveHelper.save(match) != null) {
                    savedCount++;
                }
            } catch (Exception e) {
                log.error("Fehler beim Laden von Match {}: {}", matchId, e.getMessage());
                // Weiter mit nächstem Match — kein Hard-Fail
            }
        }

        // ── LP-Zuweisung nachträglich ─────────────────────────────────────────
        if (savedCount > 0) {
            snapshotService.assignLpToMatches(accountId);
        }

        log.info("Match-Sync abgeschlossen: {} neue Matches für {}",
                savedCount, account.getDisplayName());
        return savedCount;
    }

    // ── Match-Objekt bauen ────────────────────────────────────────────────────

    private Match buildMatch(RiotMatchDto dto, UUID accountId, String puuid) {
        if (dto == null || dto.info() == null) return null;

        // Unseren Spieler in der Participant-Liste finden
        Optional<RiotMatchDto.Participant> participantOpt = dto.info().participants()
                .stream()
                .filter(p -> puuid.equals(p.puuid()))
                .findFirst();

        if (participantOpt.isEmpty()) {
            log.warn("PUUID {} nicht in Match-Participants gefunden", puuid.substring(0, 8));
            return null;
        }

        RiotMatchDto.Participant p = participantOpt.get();
        RiotMatchDto.MatchInfo info = dto.info();

        // Riot liefert gameDuration in v5 als Sekunden
        int durationSeconds = (int) info.gameDuration();
        boolean remake = p.isRemake() || durationSeconds < REMAKE_THRESHOLD_S;

        return Match.builder()
                .id(UUID.randomUUID())
                .accountId(accountId)
                .riotMatchId(extractMatchId(dto))
                .queueId(info.queueId())
                .win(p.win())
                .remake(remake)
                .champion(p.championName())
                .position(normalizePosition(p.teamPosition()))
                .kills(p.kills())
                .deaths(p.deaths())
                .assists(p.assists())
                .damageDealt(p.totalDamageDealtToChampions())
                .visionScore(p.visionScore())
                .goldEarned(p.goldEarned())
                .csTotal(p.getTotalCs())
                .durationSeconds(durationSeconds)
                .lpBefore(null)   // wird durch RankSnapshotService befüllt
                .lpAfter(null)
                .lpChange(null)
                .playedAt(Instant.ofEpochMilli(info.gameStartTimestamp()))
                .createdAt(Instant.now())
                .build();
    }

    // ── Hilfsmethoden ─────────────────────────────────────────────────────────

    /**
     * Startzeit für den Sync: Timestamp des letzten gespeicherten Matches.
     * Null = von Anfang an (erster Sync).
     */
    private Long getStartTimeForSync(UUID accountId) {
        return matchRepository.findLatestByAccountId(accountId)
                .map(m -> m.getPlayedAt().getEpochSecond())
                .orElse(null);
    }

    private String extractMatchId(RiotMatchDto dto) {
        if (dto.metadata() != null && dto.metadata().matchId() != null) {
            return dto.metadata().matchId();
        }
        return "UNKNOWN_" + UUID.randomUUID();
    }

    private String normalizePosition(String teamPosition) {
        if (teamPosition == null || teamPosition.isBlank()) return "FILL";
        return switch (teamPosition.toUpperCase()) {
            case "TOP" -> "TOP";
            case "JUNGLE" -> "JUNGLE";
            case "MIDDLE", "MID" -> "MIDDLE";
            case "BOTTOM", "BOT" -> "BOTTOM";
            case "UTILITY", "SUPPORT" -> "UTILITY";
            default -> teamPosition.toUpperCase();
        };
    }
}