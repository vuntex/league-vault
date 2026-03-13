package com.leaguevault.infrastructure.riot.dto;

import com.fasterxml.jackson.annotation.*;

import java.util.Map;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ChampionDetailResponse(
        @JsonProperty("data") Map<String, ChampionDetail> data
) {}
