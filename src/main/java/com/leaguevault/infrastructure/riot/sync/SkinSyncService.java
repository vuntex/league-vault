package com.leaguevault.infrastructure.riot.sync;

import com.leaguevault.infrastructure.riot.client.DataDragonClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.context.event.ApplicationReadyEvent;
import org.springframework.context.event.EventListener;
import org.springframework.stereotype.Service;
import reactor.core.publisher.Flux;
import reactor.core.publisher.Mono;
import reactor.core.scheduler.Schedulers;

import java.time.Duration;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;

/**
 * Orchestriert den Skin-Sync gegen die Riot Data Dragon API.
 * Enthält keine Transaktionslogik – diese liegt vollständig in {@link SkinSyncExecutor}.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class SkinSyncService {

    private final DataDragonClient dataDragonClient;
    private final SkinSyncExecutor skinSyncExecutor;

    // ── Startup ───────────────────────────────────────────────────────────────

    @EventListener(ApplicationReadyEvent.class)
    public void syncOnStartup() {
        if (skinSyncExecutor.hasExistingSkins()) {
            log.info("Skin-Katalog bereits vorhanden – überspringe initialen Sync.");
            return;
        }

        log.info("Kein Skin-Katalog gefunden – starte initialen Data Dragon Sync...");
        int savedSkins = syncAllSkins();
        log.info("Initialer Skin-Sync abgeschlossen – {} Skins gespeichert.", savedSkins);
    }

    // ── Full Sync ─────────────────────────────────────────────────────────────

    /**
     * Synchronisiert alle Champions + Skins aus Data Dragon.
     * Kann auch manuell über den AdminController aufgerufen werden.
     *
     * @return Anzahl neu gespeicherter Skins
     */
    public int syncAllSkins() {
        AtomicInteger savedCount  = new AtomicInteger(0);
        AtomicInteger failedCount = new AtomicInteger(0);

        try {
            String version = dataDragonClient.getLatestVersion().block();
            log.info("Sync mit Data Dragon Version: {}", version);

            List<String> championIds = dataDragonClient.getChampionList(version)
                    .map(response -> response.data().keySet().stream().sorted().toList())
                    .block();

            if (championIds == null || championIds.isEmpty()) {
                log.warn("Keine Champions von Data Dragon erhalten.");
                return 0;
            }

            log.info("Starte Sync für {} Champions...", championIds.size());

            Flux.fromIterable(championIds)
                    .delayElements(Duration.ofMillis(50))
                    .flatMap(championId ->
                                    dataDragonClient.getChampionDetail(version, championId)
                                            .subscribeOn(Schedulers.boundedElastic()),
                            10
                    )
                    .flatMap(champion ->
                            // Blockierender DB-Call → boundedElastic-Thread
                            Mono.fromCallable(() -> skinSyncExecutor.saveSkinsForChampion(champion))
                                    .subscribeOn(Schedulers.boundedElastic())
                                    .doOnNext(saved -> {
                                        savedCount.addAndGet(saved);
                                        if (saved > 0) {
                                            log.debug("Champion {}: {} Skins gespeichert", champion.name(), saved);
                                        }
                                    })
                                    .onErrorResume(e -> {
                                        failedCount.incrementAndGet();
                                        log.error("Fehler beim Speichern von Champion {}: {}",
                                                champion.name(), e.getMessage());
                                        return Mono.just(0);
                                    })
                    )
                    .blockLast(Duration.ofMinutes(10));

            log.info("Sync abgeschlossen – {} Skins gespeichert, {} Champions fehlgeschlagen.",
                    savedCount.get(), failedCount.get());

            return savedCount.get();

        } catch (Exception e) {
            log.error("Skin-Sync fehlgeschlagen: {}", e.getMessage(), e);
            throw new RuntimeException("Skin-Sync fehlgeschlagen: " + e.getMessage(), e);
        }
    }
}