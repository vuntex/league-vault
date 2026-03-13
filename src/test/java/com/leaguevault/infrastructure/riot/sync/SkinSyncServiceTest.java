package com.leaguevault.infrastructure.riot.sync;

import com.leaguevault.infrastructure.riot.client.DataDragonClient;
import com.leaguevault.infrastructure.riot.dto.*;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import reactor.core.publisher.Mono;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class SkinSyncServiceTest {

    @Mock DataDragonClient dataDragonClient;
    @Mock SkinSyncExecutor skinSyncExecutor;

    @InjectMocks SkinSyncService skinSyncService;

    private final ChampionDetail jinx = new ChampionDetail(
            "Jinx", "Jinx",
            List.of(
                    new SkinEntry("222000", 0, "default"),
                    new SkinEntry("222001", 1, "Mafia Jinx"),
                    new SkinEntry("222002", 2, "Firecracker Jinx")
            )
    );

    @BeforeEach
    void setUp() {
        when(dataDragonClient.getLatestVersion())
                .thenReturn(Mono.just("14.10.1"));
        when(dataDragonClient.getChampionList("14.10.1"))
                .thenReturn(Mono.just(new ChampionListResponse(
                        Map.of("Jinx", new ChampionSummary("Jinx", "Jinx"))
                )));
        when(dataDragonClient.getChampionDetail("14.10.1", "Jinx"))
                .thenReturn(Mono.just(jinx));
    }

    @Test
    void syncAllSkins_delegatesToExecutorPerChampion() {
        when(skinSyncExecutor.saveSkinsForChampion(jinx)).thenReturn(3);

        int saved = skinSyncService.syncAllSkins();

        assertThat(saved).isEqualTo(3);
        verify(skinSyncExecutor).saveSkinsForChampion(jinx);
    }

    @Test
    void syncOnStartup_skipsWhenSkinsAlreadyExist() {
        when(skinSyncExecutor.hasExistingSkins()).thenReturn(true);

        skinSyncService.syncOnStartup();

        verify(dataDragonClient, never()).getLatestVersion();
        verify(skinSyncExecutor, never()).saveSkinsForChampion(any());
    }

    @Test
    void syncOnStartup_runsFullSyncWhenEmpty() {
        when(skinSyncExecutor.hasExistingSkins()).thenReturn(false);
        when(skinSyncExecutor.saveSkinsForChampion(any())).thenReturn(3);

        skinSyncService.syncOnStartup();

        verify(skinSyncExecutor).saveSkinsForChampion(jinx);
    }

    @Test
    void syncAllSkins_continuesWhenOneChampionFails() {
        when(dataDragonClient.getChampionList("14.10.1"))
                .thenReturn(Mono.just(new ChampionListResponse(Map.of(
                        "Jinx", new ChampionSummary("Jinx", "Jinx"),
                        "Ahri", new ChampionSummary("Ahri", "Ahri")
                ))));
        when(dataDragonClient.getChampionDetail(eq("14.10.1"), eq("Ahri")))
                .thenReturn(Mono.just(new ChampionDetail("Ahri", "Ahri", List.of())));

        when(skinSyncExecutor.saveSkinsForChampion(jinx))
                .thenThrow(new RuntimeException("DB Fehler"));
        when(skinSyncExecutor.saveSkinsForChampion(argThat(c -> "Ahri".equals(c.id()))))
                .thenReturn(2);

        // Kein Exception trotz Fehler bei Jinx
        int saved = skinSyncService.syncAllSkins();
        assertThat(saved).isEqualTo(2);
    }
}