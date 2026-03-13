package com.leaguevault.domain.model;

import java.util.List;

public record SkinPage(
        List<Skin> skins,
        int page,
        int size,
        long totalElements,
        int totalPages
) {}
