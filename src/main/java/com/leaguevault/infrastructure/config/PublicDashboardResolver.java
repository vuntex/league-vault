package com.leaguevault.infrastructure.config;

import com.leaguevault.infrastructure.persistence.repository.JpaAccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Component;

import java.util.UUID;

/**
 * Löst beim Applikationsstart die konfigurierten Summoner-Namen (Name + Tag)
 * zu Datenbank-UUIDs auf und speichert sie in {@link PublicDashboardConfig}.
 *
 * Läuft einmalig nach dem Start — kein Neustart nötig solange sich die
 * Account-IDs in der DB nicht ändern.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class PublicDashboardResolver {

    private final PublicDashboardConfig config;
    private final JpaAccountRepository accountRepository;

    @EventListener(ApplicationReadyEvent.class)
    public void resolveAccountIds() {
        var entries = PublicDashboardConfig.WHITELISTED_ACCOUNTS;
        if (entries.isEmpty()) {
            log.debug("PublicDashboard: keine Accounts konfiguriert, übersprungen.");
            return;
        }

        log.info("PublicDashboard: löse {} Account(s) auf...", entries.size());

        for (var entry : entries) {
            var matches = accountRepository
                    .findBySummonerNameIgnoreCaseAndTagLineIgnoreCase(entry.name(), entry.tag());

            if (matches.isEmpty()) {
                log.warn("PublicDashboard: Account '{}#{}' nicht in der DB gefunden – übersprungen.",
                        entry.name(), entry.tag());
                continue;
            }

            for (var entity : matches) {
                UUID id = entity.getId();
                config.getResolvedIds().add(id);
                log.info("PublicDashboard: '{}#{}' → {} freigegeben.",
                        entry.name(), entry.tag(), id);
            }
        }

        log.info("PublicDashboard: {} Account-ID(s) freigegeben.", config.getResolvedIds().size());
    }
}
