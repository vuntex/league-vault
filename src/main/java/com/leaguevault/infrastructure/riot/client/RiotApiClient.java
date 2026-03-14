package com.leaguevault.infrastructure.riot.client;

import com.leaguevault.infrastructure.riot.dto.RiotAccountDto;
import com.leaguevault.infrastructure.riot.dto.RiotLeagueEntryDto;
import com.leaguevault.infrastructure.riot.dto.RiotSummonerDto;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

@Slf4j
@Component
public class RiotApiClient {

    private final WebClient webClient;
    private final String apiKey;

    // Routing-Value pro Region
    private static final Map<String, String> ROUTING = Map.of(
            "EUW",  "europe",
            "EUNE", "europe",
            "TR",   "europe",
            "RU",   "europe",
            "NA",   "americas",
            "BR",   "americas",
            "LAN",  "americas",
            "LAS",  "americas",
            "KR",   "asia",
            "JP",   "asia"
    );

    public RiotApiClient(
            WebClient.Builder builder,
            @Value("${riot.api.key}") String apiKey
    ) {
        this.apiKey = apiKey;
        this.webClient = builder
                .defaultHeader("X-Riot-Token", apiKey)
                .build();
    }

    /**
     * Holt PUUID via Riot Account API (region-übergreifend).
     * Endpoint: /riot/account/v1/accounts/by-riot-id/{gameName}/{tagLine}
     */
    public Mono<RiotAccountDto> getAccountByRiotId(
            String gameName, String tagLine, String region
    ) {
        String routing = ROUTING.getOrDefault(region.toUpperCase(), "europe");
        String url = "https://" + routing + ".api.riotgames.com"
                + "/riot/account/v1/accounts/by-riot-id/{gameName}/{tagLine}";

        log.debug("Fetching Riot account: {}#{} via {}", gameName, tagLine, routing);

        return webClient.get()
                .uri(url, gameName, tagLine)
                .retrieve()
                .bodyToMono(RiotAccountDto.class)
                .doOnError(e -> log.error("Riot Account API error: {}", e.getMessage()));
    }

    /**
     * Holt Summoner-Daten via PUUID.
     * Endpoint: /lol/summoner/v4/summoners/by-puuid/{encryptedPUUID}
     */
    public Mono<RiotSummonerDto> getSummonerByPuuid(String puuid, String region) {
        String url = "https://" + region.toLowerCase() + ".api.riotgames.com"
                + "/lol/summoner/v4/summoners/by-puuid/{puuid}";

        return webClient.get()
                .uri(url, puuid)
                .retrieve()
                .bodyToMono(RiotSummonerDto.class)
                .doOnError(e -> log.error("Riot Summoner API error: {}", e.getMessage()));
    }

    /**
     * Holt Ranked-Daten für einen Summoner.
     * Endpoint: /lol/league/v4/entries/by-summoner/{encryptedSummonerId}
     */
    public Mono<List<RiotLeagueEntryDto>> getLeagueEntries(
            String summonerId, String region
    ) {
        String url = "https://" + region.toLowerCase() + ".api.riotgames.com"
                + "/lol/league/v4/entries/by-puuid/{summonerId}";

        return webClient.get()
                .uri(url, summonerId)
                .retrieve()
                .bodyToFlux(RiotLeagueEntryDto.class)
                .collectList()
                .doOnError(e -> log.error("Riot League API error: {}", e.getMessage()));
    }

    public WebClient getRawWebClient() {
        return webClient;
    }
}