package com.leaguevault.infrastructure.riot.sync;

import com.leaguevault.domain.model.Skin;
import com.leaguevault.domain.repository.SkinRepository;
import com.leaguevault.infrastructure.riot.client.DataDragonClient;
import com.leaguevault.infrastructure.riot.dto.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;


/**
 * Führt die eigentliche DB-Arbeit beim Skin-Sync durch.
 * Jeder Skin wird über {@link SkinPersistenceHelper#saveSingleSkin} in einer eigenen
 * Transaktion gespeichert – ein Fehler bei einem Skin beeinflusst die übrigen nicht.
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SkinSyncExecutor {

    private final SkinRepository skinRepository;
    private final SkinPersistenceHelper skinPersistenceHelper;

    /**
     * Speichert alle Skins eines Champions.
     * Jeder einzelne Skin läuft in einer eigenen Transaktion ({@link SkinPersistenceHelper#saveSingleSkin}),
     * sodass ein Fehler bei einem Skin die übrigen nicht beeinflusst.
     *
     * @return Anzahl neu gespeicherter Skins für diesen Champion
     */
    public int saveSkinsForChampion(ChampionDetail champion) {
        if (champion.skins() == null) return 0;

        int saved = 0;
        for (SkinEntry entry : champion.skins()) {
            // Classic Skin (num == 0) überspringen
            if (entry.num() == 0) continue;

            long riotSkinId = Long.parseLong(entry.id());

            Skin skin = Skin.builder()
                    .riotSkinId(riotSkinId)
                    .championId(champion.id())
                    .championName(champion.name())
                    .skinName(entry.name())
                    .splashUrl(DataDragonClient.splashUrl(champion.id(), entry.num()))
                    .loadingUrl(DataDragonClient.loadingUrl(champion.id(), entry.num()))
                    .build();

            if (skinPersistenceHelper.saveSingleSkin(skin)) {
                saved++;
            }
        }

        return saved;
    }

    /**
     * Prüft ob bereits Skins in der DB vorhanden sind.
     */
    @Transactional(readOnly = true)
    public boolean hasExistingSkins() {
        return !skinRepository.findAll().isEmpty();
    }
}
