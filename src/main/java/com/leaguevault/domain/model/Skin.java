package com.leaguevault.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.util.UUID;

@Getter
@Builder
public class Skin {

    private final UUID id;
    private final long riotSkinId;
    private final String championId;
    private final String championName;
    private final String skinName;
    private final String splashUrl;
    private final String loadingUrl;
}