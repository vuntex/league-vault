package com.leaguevault.infrastructure.riot.sync;

import com.leaguevault.domain.model.Skin;
import com.leaguevault.domain.repository.SkinRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

/**
 * Hilfskomponente für das atomare Speichern einzelner Skins.
 * In einer separaten Bean, damit Spring den {@code @Transactional(REQUIRES_NEW)}-Proxy
 * korrekt anwenden kann (Self-Invocation-Problem vermieden).
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class SkinPersistenceHelper {

    private final SkinRepository skinRepository;

    /**
     * Speichert einen einzelnen Skin in einer eigenen, neuen Transaktion.
     * REQUIRES_NEW stellt sicher, dass ein Unique-Constraint-Fehler (Race Condition)
     * nur diese eine Transaktion rollt zurück – alle anderen bleiben unberührt.
     *
     * @return {@code true} wenn der Skin neu gespeichert wurde, {@code false} wenn er bereits existiert
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    public boolean saveSingleSkin(Skin skin) {
        if (skinRepository.existsByRiotSkinId(skin.getRiotSkinId())) {
            return false;
        }
        try {
            skinRepository.save(skin);
            return true;
        } catch (DataIntegrityViolationException e) {
            // Anderer Thread hat denselben Skin gleichzeitig eingefügt – ignorieren
            log.debug("Skin {} bereits von anderem Thread gespeichert, wird übersprungen.", skin.getRiotSkinId());
            return false;
        }
    }
}
