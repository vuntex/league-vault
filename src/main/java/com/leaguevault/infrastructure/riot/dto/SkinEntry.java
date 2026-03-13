package com.leaguevault.infrastructure.riot.dto;

import com.fasterxml.jackson.annotation.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SkinEntry(
        @JsonProperty("id")   String id,    // "21000" = championKey * 1000 + skinNum
        @JsonProperty("num")  int num,       // Skin-Nummer (0 = Default)
        @JsonProperty("name") String name    // "default" oder echter Skin-Name
) {}
