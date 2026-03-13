package com.leaguevault.infrastructure.riot.dto;

import com.fasterxml.jackson.annotation.*;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ChampionDetail(
        @JsonProperty("id")    String id,
        @JsonProperty("name")  String name,
        @JsonProperty("skins") List<SkinEntry> skins
) {}
