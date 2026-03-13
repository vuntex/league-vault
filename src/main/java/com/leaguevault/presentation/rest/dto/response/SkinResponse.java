package com.leaguevault.presentation.rest.dto.response;

import com.leaguevault.domain.model.Skin;

import java.util.UUID;

public record SkinResponse(
        UUID id,
        long riotSkinId,
        String championId,
        String championName,
        String skinName,
        String splashUrl,
        String loadingUrl
) {
    public static SkinResponse from(Skin skin) {
        return new SkinResponse(
                skin.getId(),
                skin.getRiotSkinId(),
                skin.getChampionId(),
                skin.getChampionName(),
                skin.getSkinName(),
                skin.getSplashUrl(),
                skin.getLoadingUrl()
        );
    }
}
