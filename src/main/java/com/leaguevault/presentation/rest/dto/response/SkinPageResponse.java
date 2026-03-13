package com.leaguevault.presentation.rest.dto.response;

import com.leaguevault.domain.model.SkinPage;

import java.util.List;

public record SkinPageResponse(
        List<SkinResponse> skins,
        int page,
        int size,
        long totalElements,
        int totalPages
) {
    public static SkinPageResponse from(SkinPage page) {
        return new SkinPageResponse(
                page.skins().stream().map(SkinResponse::from).toList(),
                page.page(),
                page.size(),
                page.totalElements(),
                page.totalPages()
        );
    }
}
