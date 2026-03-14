package com.leaguevault.infrastructure.riot.sync;

import com.leaguevault.domain.model.Account;
import com.leaguevault.domain.repository.AccountRepository;
import com.leaguevault.infrastructure.riot.client.RateLimitedRiotClient.Priority;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Täglicher Background-Sync aller Accounts um 04:00 Uhr.
 *
 * Alle Accounts werden sequenziell durch den Rate-Limiter geschleust
 * (LOW-Priorität → manuelle User-Aktionen haben immer Vorrang).
 *
 * Aktivieren: @EnableScheduling in LeagueVaultApplication
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class MatchSyncScheduler {

    private final MatchSyncService  matchSyncService;
    private final AccountRepository accountRepository;

    /**
     * Täglich um 04:00 Uhr — alle Accounts synchen.
     * cron: Sekunde Minute Stunde Tag Monat Wochentag
     */
    @Scheduled(cron = "0 0 4 * * *")
    public void dailySync() {
        log.info("=== Täglicher Match-Sync gestartet ===");

        // Alle Accounts aller User holen
        // Kein userId-Filter nötig — Scheduler hat vollen Zugriff
        List<Account> accounts = accountRepository.findAll();

        if (accounts.isEmpty()) {
            log.info("Keine Accounts vorhanden, Sync übersprungen");
            return;
        }

        AtomicInteger totalNew = new AtomicInteger(0);
        AtomicInteger errors   = new AtomicInteger(0);

        log.info("Synche {} Accounts...", accounts.size());

        for (Account account : accounts) {
            if (account.getPuuid() == null) {
                log.debug("Account {} hat keine PUUID, übersprungen", account.getId());
                continue;
            }
            try {
                int newMatches = matchSyncService.syncAccount(account.getId(), Priority.LOW);
                totalNew.addAndGet(newMatches);
            } catch (Exception e) {
                errors.incrementAndGet();
                log.error("Sync-Fehler für account={}: {}", account.getId(), e.getMessage());
            }
        }

        log.info("=== Täglicher Match-Sync abgeschlossen: {} neue Matches, {} Fehler ===",
                totalNew.get(), errors.get());
    }
}