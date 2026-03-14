package com.leaguevault.infrastructure.riot.client;

import com.leaguevault.infrastructure.riot.dto.RiotMatchDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClientResponseException;

import java.time.Instant;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Semaphore;
import java.util.concurrent.TimeUnit;

/**
 * Rate-limitierter Riot API Client für Match-v5.
 *
 * Implementiert einen gleitenden Zeitfenster-Limiter:
 *   - 20 Requests / Sekunde
 *   - 100 Requests / 2 Minuten
 *
 * Bei 429-Antworten von Riot wird der Retry-After Header ausgewertet
 * und der Client pausiert entsprechend.
 *
 * Prioritäten:
 *   HIGH   → Account gerade aktiv geöffnet (direkter User-Trigger)
 *   MEDIUM → Account zuletzt aktiv < 2h
 *   LOW    → Hintergrund-Sync
 */
@Slf4j
@Component
public class RateLimitedRiotClient {

    public enum Priority { HIGH, MEDIUM, LOW }

    private static final int MAX_PER_SECOND     = 20;
    private static final int MAX_PER_TWO_MINUTES = 100;

    // Gleitendes Fenster: Timestamps der letzten Requests
    private final Deque<Instant> windowSecond     = new ArrayDeque<>();
    private final Deque<Instant> windowTwoMinutes = new ArrayDeque<>();
    private final Object         lock             = new Object();

    // Verhindert parallele Requests (alles sequenziell durch den Rate-Limiter)
    private final Semaphore semaphore = new Semaphore(1);

    private final RiotApiClient riotApiClient;

    public RateLimitedRiotClient(RiotApiClient riotApiClient) {
        this.riotApiClient = riotApiClient;
    }

    // ── Match-IDs holen ───────────────────────────────────────────────────────

    /**
     * Holt Match-IDs für einen Account seit einem bestimmten Zeitpunkt.
     *
     * @param puuid       PUUID des Accounts
     * @param routing     Routing-Region ("europe", "americas", "asia")
     * @param startTime   Unix-Timestamp in Sekunden, null = alles
     * @param count       Max. Anzahl IDs (max. 100)
     * @param priority    Priorität in der Queue
     */
    public List<String> getMatchIds(
            String puuid, String routing,
            Long startTime, int count,
            Priority priority
    ) {
        return executeWithRateLimit(() -> {
            String url = "https://" + routing + ".api.riotgames.com"
                    + "/lol/match/v5/matches/by-puuid/{puuid}/ids"
                    + "?queue=420&type=ranked&start=0&count=" + count
                    + (startTime != null ? "&startTime=" + startTime : "");

            return riotApiClient.getRawWebClient()
                    .get()
                    .uri(url, puuid)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<String>>() {})
                    .block();
        }, priority, "getMatchIds/" + puuid.substring(0, 8));
    }

    /**
     * Holt alle Queue-Typen (Ranked + ARAM + Normal).
     * Für Accounts die auch ARAM tracken wollen.
     */
    public List<String> getAllMatchIds(
            String puuid, String routing,
            Long startTime, int count,
            Priority priority
    ) {
        return executeWithRateLimit(() -> {
            String url = "https://" + routing + ".api.riotgames.com"
                    + "/lol/match/v5/matches/by-puuid/{puuid}/ids"
                    + "?start=0&count=" + count
                    + (startTime != null ? "&startTime=" + startTime : "");

            return riotApiClient.getRawWebClient()
                    .get()
                    .uri(url, puuid)
                    .retrieve()
                    .bodyToMono(new ParameterizedTypeReference<List<String>>() {})
                    .block();
        }, priority, "getAllMatchIds/" + puuid.substring(0, 8));
    }

    // ── Match-Details holen ───────────────────────────────────────────────────

    public RiotMatchDto getMatch(String matchId, String routing, Priority priority) {
        return executeWithRateLimit(() ->
                        riotApiClient.getRawWebClient()
                                .get()
                                .uri("https://" + routing + ".api.riotgames.com"
                                        + "/lol/match/v5/matches/{matchId}", matchId)
                                .retrieve()
                                .bodyToMono(RiotMatchDto.class)
                                .block(),
                priority, "getMatch/" + matchId
        );
    }

    // ── Rate-Limit-Kern ───────────────────────────────────────────────────────

    @FunctionalInterface
    private interface RiotCall<T> {
        T execute() throws Exception;
    }

    private <T> T executeWithRateLimit(RiotCall<T> call, Priority priority, String label) {
        int retries = 0;
        while (retries < 3) {
            try {
                semaphore.acquire();
                try {
                    waitForSlot(priority);
                    T result = call.execute();
                    recordRequest();
                    return result;
                } finally {
                    semaphore.release();
                }
            } catch (WebClientResponseException.TooManyRequests e) {
                retries++;
                long retryAfter = parseRetryAfter(e);
                log.warn("[RateLimit] 429 für {} – warte {}s (Versuch {}/3)",
                        label, retryAfter, retries);
                sleep(retryAfter * 1000);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new RuntimeException("Rate-Limiter unterbrochen", e);
            } catch (Exception e) {
                if (e instanceof RuntimeException re) throw re;
                throw new RuntimeException(e);
            }
        }
        throw new RuntimeException("Riot API Rate-Limit nach 3 Versuchen nicht überwunden: " + label);
    }

    /**
     * Wartet bis ein Request-Slot frei ist.
     * LOW-Priorität: extra 50ms Puffer damit HIGH/MEDIUM bevorzugt werden.
     */
    private void waitForSlot(Priority priority) throws InterruptedException {
        if (priority == Priority.LOW) Thread.sleep(50);

        while (true) {
            synchronized (lock) {
                Instant now = Instant.now();
                evictOldEntries(now);

                boolean secondOk     = windowSecond.size()     < MAX_PER_SECOND;
                boolean twoMinuteOk  = windowTwoMinutes.size() < MAX_PER_TWO_MINUTES;

                if (secondOk && twoMinuteOk) return;

                long waitMs = computeWaitMs(now);
                log.debug("[RateLimit] Slot belegt, warte {}ms (1s:{}/{}, 2m:{}/{})",
                        waitMs,
                        windowSecond.size(), MAX_PER_SECOND,
                        windowTwoMinutes.size(), MAX_PER_TWO_MINUTES);
                lock.wait(waitMs);
            }
        }
    }

    private void recordRequest() {
        synchronized (lock) {
            Instant now = Instant.now();
            windowSecond.addLast(now);
            windowTwoMinutes.addLast(now);
            lock.notifyAll();
        }
    }

    private void evictOldEntries(Instant now) {
        Instant secondCutoff     = now.minusMillis(1_000);
        Instant twoMinuteCutoff  = now.minusMillis(120_000);
        while (!windowSecond.isEmpty()
                && windowSecond.peekFirst().isBefore(secondCutoff)) {
            windowSecond.pollFirst();
        }
        while (!windowTwoMinutes.isEmpty()
                && windowTwoMinutes.peekFirst().isBefore(twoMinuteCutoff)) {
            windowTwoMinutes.pollFirst();
        }
    }

    private long computeWaitMs(Instant now) {
        // Wie lange bis der älteste Eintrag aus dem Fenster fällt
        if (windowSecond.size() >= MAX_PER_SECOND && !windowSecond.isEmpty()) {
            return 1000 - (now.toEpochMilli() - windowSecond.peekFirst().toEpochMilli()) + 10;
        }
        if (windowTwoMinutes.size() >= MAX_PER_TWO_MINUTES && !windowTwoMinutes.isEmpty()) {
            return 120_000 - (now.toEpochMilli() - windowTwoMinutes.peekFirst().toEpochMilli()) + 10;
        }
        return 100;
    }

    private long parseRetryAfter(WebClientResponseException.TooManyRequests e) {
        try {
            String header = e.getHeaders().getFirst("Retry-After");
            return header != null ? Long.parseLong(header) : 5L;
        } catch (NumberFormatException ex) {
            return 5L;
        }
    }

    private void sleep(long ms) {
        try { TimeUnit.MILLISECONDS.sleep(ms); }
        catch (InterruptedException ie) { Thread.currentThread().interrupt(); }
    }

    // ── Routing-Helper ────────────────────────────────────────────────────────

    private static final Map<String, String> ROUTING = Map.of(
            "EUW",  "europe", "EUNE", "europe", "TR", "europe", "RU", "europe",
            "NA",   "americas", "BR", "americas", "LAN", "americas", "LAS", "americas",
            "KR",   "asia", "JP", "asia"
    );

    public static String routingFor(String region) {
        return ROUTING.getOrDefault(region.toUpperCase(), "europe");
    }
}