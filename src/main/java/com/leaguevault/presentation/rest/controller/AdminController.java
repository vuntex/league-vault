package com.leaguevault.presentation.rest.controller;

import com.leaguevault.infrastructure.riot.sync.SkinSyncService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.Instant;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/admin")
@RequiredArgsConstructor
public class AdminController {

    private final SkinSyncService skinSyncService;

    /**
     * Manueller Skin-Sync – nützlich nach einem neuen LoL-Patch.
     *
     * POST /api/v1/admin/skins/sync
     *
     * Hinweis: Dieser Endpoint sollte in Produktion durch eine
     * zusätzliche Role-basierte Absicherung geschützt werden.
     */
    @PostMapping("/skins/sync")
    public ResponseEntity<Map<String, Object>> syncSkins() {
        log.info("Manueller Skin-Sync gestartet");
        Instant start = Instant.now();

        int saved = skinSyncService.syncAllSkins();

        long durationMs = Instant.now().toEpochMilli() - start.toEpochMilli();

        return ResponseEntity.ok(Map.of(
                "savedSkins", saved,
                "durationMs", durationMs,
                "syncedAt", Instant.now().toString()
        ));
    }
}
