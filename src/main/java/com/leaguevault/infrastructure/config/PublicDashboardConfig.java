package com.leaguevault.infrastructure.config;

import lombok.Getter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.access.AccessDeniedException;

import java.util.List;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.CopyOnWriteArraySet;

/**
 * Konfiguration für das öffentliche Dashboard.
 *
 * Accounts die öffentlich sichtbar sein sollen werden hier per Konstante
 * im Code festgelegt (Name + Tag). Die UUIDs werden einmalig beim Start
 * durch den PublicDashboardResolver aus der DB aufgelöst und gecacht.
 */
@Slf4j
@Getter
@Configuration
public class PublicDashboardConfig {

    // ── Hier die freigegebenen Accounts eintragen ─────────────────────────────
    public static final List<AccountEntry> WHITELISTED_ACCOUNTS = List.of(
            new AccountEntry("ChicoTicoo", "Chico"),
            new AccountEntry("Vuntex", "0001"),
            new AccountEntry("RKN WasterDA", "EUW"),
            new AccountEntry("PeePee", "7057")
    );
    // ─────────────────────────────────────────────────────────────────────────

    /** Zur Laufzeit aufgelöste UUIDs — befüllt durch PublicDashboardResolver */
    private final Set<UUID> resolvedIds = new CopyOnWriteArraySet<>();

    public record AccountEntry(String name, String tag) {}

    public boolean isWhitelisted(UUID accountId) {
        return resolvedIds.contains(accountId);
    }

    public void assertWhitelisted(UUID accountId) {
        if (!isWhitelisted(accountId)) {
            throw new AccessDeniedException(
                    "Account ist nicht für das öffentliche Dashboard freigegeben"
            );
        }
    }
}
