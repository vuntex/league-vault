package com.leaguevault.application.handler.account;

import com.leaguevault.application.bus.CommandHandler;
import com.leaguevault.application.command.RefreshAccountRankCommand;
import com.leaguevault.domain.exception.RefreshCooldownException;
import com.leaguevault.domain.model.*;
import com.leaguevault.domain.repository.AccountRepository;
import com.leaguevault.infrastructure.config.RefreshConfig;
import com.leaguevault.infrastructure.riot.client.*;
import com.leaguevault.infrastructure.riot.sync.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class RefreshAccountRankHandler
        implements CommandHandler<RefreshAccountRankCommand, Void> {

    private final AccountRepository accountRepository;
    private final RiotApiClient riotApiClient;
    private final RefreshConfig refreshConfig;
    private final RankSnapshotService rankSnapshotService;
    private final MatchSyncService matchSyncService;

    @Override
    public Void handle(RefreshAccountRankCommand cmd) {
        Account account = accountRepository.findById(cmd.accountId())
                .orElseThrow(() -> new IllegalArgumentException("Account nicht gefunden"));

        if (!account.getUserId().equals(cmd.userId())) {
            throw new AccessDeniedException("Kein Zugriff auf diesen Account");
        }

        // ── Cooldown prüfen ───────────────────────────────────────────────
        if (account.getRankLastUpdated() != null) {
            Instant cooldownEnd = account.getRankLastUpdated()
                    .plusSeconds(refreshConfig.getCooldownMinutes() * 60L);
            if (Instant.now().isBefore(cooldownEnd)) {
                throw new RefreshCooldownException(cooldownEnd);
            }
        }

        // ── Summoner-ID nachladen falls noch nicht vorhanden ──────────────
        String summonerId = account.getSummonerId();
        int profileIconId = account.getProfileIconId();
        int summonerLevel = account.getSummonerLevel();

        if (summonerId == null || summonerId.isBlank()) {
            var summoner = riotApiClient
                    .getSummonerByPuuid(account.getPuuid(), account.getRegion())
                    .block();
            if (summoner != null) {
                summonerId    = summoner.id();
                profileIconId = summoner.profileIconId();
                summonerLevel = summoner.summonerLevel();
            }
        }

        // ── Rank-Daten von Riot holen ─────────────────────────────────────
        RankInfo updatedRank = account.getRankInfo(); // Fallback: bestehender Rank

        if (account.getPuuid() != null) {
            var entries = riotApiClient
                    .getLeagueEntries(account.getPuuid(), account.getRegion())
                    .block();

            if (entries != null) {
                // Solo/Duo Queue bevorzugen, Flex als Fallback
                var entry = entries.stream()
                        .filter(e -> "RANKED_SOLO_5x5".equals(e.queueType()))
                        .findFirst()
                        .or(() -> entries.stream()
                                .filter(e -> "RANKED_FLEX_SR".equals(e.queueType()))
                                .findFirst())
                        .orElse(null);

                if (entry != null) {
                    updatedRank = RankInfo.builder()
                            .tier(entry.tier())
                            .division(entry.rank())
                            .leaguePoints(entry.leaguePoints())
                            .wins(entry.wins())
                            .losses(entry.losses())
                            .build();
                } else {
                    // Unranked
                    updatedRank = RankInfo.builder()
                            .tier("UNRANKED").division("")
                            .leaguePoints(0).wins(0).losses(0)
                            .build();
                }
            }
        }

        Account refreshed = accountRepository.save(account
                .withSummonerId(summonerId)
                .withSummonerLevel(summonerLevel)
                .withProfileIconId(profileIconId)
                .withRankInfo(updatedRank)
                .withRankLastUpdated(Instant.now())
                .withUpdatedAt(Instant.now()));

        rankSnapshotService.saveSnapshot(refreshed.getId(), updatedRank);
        matchSyncService.syncAccount(refreshed.getId(), RateLimitedRiotClient.Priority.MEDIUM);

        log.info("Refreshed rank for account={} → {}", cmd.accountId(), updatedRank.getFullRank());
        return null;
    }
}
