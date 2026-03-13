package com.leaguevault.presentation.rest.controller;

import com.leaguevault.application.bus.QueryBus;
import com.leaguevault.application.query.skin.*;
import com.leaguevault.domain.model.Skin;
import com.leaguevault.domain.model.SkinPage;
import com.leaguevault.presentation.rest.dto.response.*;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/v1/skins")
@RequiredArgsConstructor
public class SkinController {

    private final QueryBus queryBus;

    // ── GET /api/v1/skins ─────────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<SkinListResponse> getAllSkins() {
        List<Skin> skins = queryBus.dispatch(new GetAllSkinsQuery());
        List<SkinResponse> responses = skins.stream()
                .map(SkinResponse::from)
                .toList();
        return ResponseEntity.ok(new SkinListResponse(responses));
    }

    // ── GET /api/v1/skins/search?q=&page=0&size=20 ───────────────────────────

    @GetMapping("/search")
    public ResponseEntity<SkinPageResponse> searchSkins(
            @RequestParam(required = false) String q,
            @RequestParam(defaultValue = "0")  int page,
            @RequestParam(defaultValue = "20") int size
    ) {
        SkinPage result = queryBus.dispatch(new SearchSkinsQuery(q, page, size));
        return ResponseEntity.ok(SkinPageResponse.from(result));
    }

    // ── GET /api/v1/skins/champion/{championId} ───────────────────────────────

    @GetMapping("/champion/{championId}")
    public ResponseEntity<SkinListResponse> getSkinsByChampion(
            @PathVariable String championId
    ) {
        List<Skin> skins = queryBus.dispatch(new GetSkinsByChampionQuery(championId));
        List<SkinResponse> responses = skins.stream()
                .map(SkinResponse::from)
                .toList();
        return ResponseEntity.ok(new SkinListResponse(responses));
    }
}

