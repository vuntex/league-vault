package com.leaguevault.infrastructure.riot.dto;

import com.fasterxml.jackson.annotation.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ChampionSummary(
        @JsonProperty("id") String id,    // z.B. "Jinx"
        @JsonProperty("name") String name   // z.B. "Jinx"
) {
}