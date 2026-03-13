package com.leaguevault.infrastructure.riot.client;

import com.leaguevault.infrastructure.riot.dto.*;
import lombok.extern.slf4j.Slf4j;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;

@Slf4j
@Component
public class DataDragonClient {

    private static final String BASE_URL    = "https://ddragon.leagueoflegends.com";
    private static final String LOCALE      = "en_US";

    private final WebClient webClient;

    public DataDragonClient(WebClient.Builder builder) {
        this.webClient = builder
                .baseUrl(BASE_URL)
                .build();
    }

    // ── Aktuelle Patch-Version ────────────────────────────────────────────────

    /**
     * Gibt die neueste verfügbare Patch-Version zurück, z.B. "14.10.1".
     */
    public Mono<String> getLatestVersion() {
        return webClient.get()
                .uri("/api/versions.json")
                .retrieve()
                // Hier nutzen wir eine ParameterizedTypeReference, um eine Liste zu parsen
                .bodyToMono(new ParameterizedTypeReference<List<String>>() {})
                // Aus der Liste nehmen wir das erste Element
                .map(List::getFirst)
                .doOnNext(v -> log.debug("Data Dragon latest version: {}", v))
                .doOnError(e -> log.error("Failed to fetch DDragon version: {}", e.getMessage()));
    }

    // ── Champion-Liste ────────────────────────────────────────────────────────

    /**
     * Gibt eine Map aller Champions zurück (nur ID + Name, kein Skin-Detail).
     * Genutzt um zu wissen welche Champions es gibt.
     */
    public Mono<ChampionListResponse> getChampionList(String version) {
        return webClient.get()
                .uri("/cdn/{version}/data/{locale}/champion.json", version, LOCALE)
                .retrieve()
                .bodyToMono(ChampionListResponse.class)
                .doOnError(e -> log.error("Failed to fetch champion list: {}", e.getMessage()));
    }

    // ── Champion-Detail (mit Skins) ───────────────────────────────────────────

    /**
     * Gibt die vollständigen Daten eines Champions inkl. aller Skin-Einträge zurück.
     * Für jeden Champion muss ein separater Request gemacht werden.
     */
    public Mono<ChampionDetail> getChampionDetail(String version, String championId) {
        return webClient.get()
                .uri("/cdn/{version}/data/{locale}/champion/{champion}.json",
                        version, LOCALE, championId)
                .retrieve()
                .bodyToMono(ChampionDetailResponse.class)
                .mapNotNull(response -> response.data() != null
                        ? response.data().get(championId)
                        : null)
                .doOnError(e -> log.error("Failed to fetch champion detail {}: {}",
                        championId, e.getMessage()));
    }

    // ── URL-Builder (kein HTTP-Call nötig) ───────────────────────────────────

    /**
     * Splash Art URL – großes Artwork wie im LoL-Client.
     * Format: /cdn/img/champion/splash/{ChampionId}_{skinNum}.jpg
     */
    public static String splashUrl(String championId, int skinNum) {
        return BASE_URL + "/cdn/img/champion/splash/" + championId + "_" + skinNum + ".jpg";
    }

    /**
     * Loading Screen URL – das schmale Bild das beim Laden angezeigt wird.
     */
    public static String loadingUrl(String championId, int skinNum) {
        return BASE_URL + "/cdn/img/champion/loading/" + championId + "_" + skinNum + ".jpg";
    }
}
