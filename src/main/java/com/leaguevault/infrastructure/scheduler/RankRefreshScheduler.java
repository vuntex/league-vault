package com.leaguevault.infrastructure.scheduler;

import com.leaguevault.domain.model.Account;
import com.leaguevault.domain.exception.RefreshCooldownException;
import com.leaguevault.domain.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Aktualisiert automatisch die Rank-Daten aller Accounts.
 * Läuft alle {@code league-vault.refresh.scheduler-interval-ms} Millisekunden.
 * Accounts im Cooldown werden automatisch vom Handler übersprungen (RefreshCooldownException).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class RankRefreshScheduler {

    private final AccountRepository accountRepository;
    private final AccountRankRefresher accountRankRefresher;

    @Scheduled(fixedDelayString = "${league-vault.refresh.scheduler-interval-ms:900000}")
    public void refreshAllRanks() {
        List<Account> accounts = accountRepository.findAll();
        if (accounts.isEmpty()) {
            return;
        }

        AtomicInteger updated = new AtomicInteger();
        AtomicInteger skipped = new AtomicInteger();
        AtomicInteger failed  = new AtomicInteger();

        log.info("Rank-Scheduler: starte Refresh für {} Accounts", accounts.size());

        for (Account account : accounts) {
            if (account.getPuuid() == null) {
                skipped.incrementAndGet();
                continue;
            }

            try {
                accountRankRefresher.refresh(account);
                updated.incrementAndGet();
            } catch (Exception e) {
                // RefreshCooldownException → Cooldown noch aktiv, kein echter Fehler
                if (e instanceof RefreshCooldownException) {
                    skipped.incrementAndGet();
                } else {
                    failed.incrementAndGet();
                    log.warn("Rank-Scheduler: Fehler bei Account={}: {}", account.getId(), e.getMessage());
                }
            }
        }

        log.info("Rank-Scheduler: abgeschlossen – {} aktualisiert, {} übersprungen, {} fehlgeschlagen",
                updated.get(), skipped.get(), failed.get());
    }
}
