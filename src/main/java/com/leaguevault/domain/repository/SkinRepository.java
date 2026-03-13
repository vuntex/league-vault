package com.leaguevault.domain.repository;

import com.leaguevault.domain.model.Skin;
import com.leaguevault.domain.model.SkinPage;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface SkinRepository {

    Skin save(Skin skin);

    Optional<Skin> findById(UUID id);

    Optional<Skin> findByRiotSkinId(long riotSkinId);

    List<Skin> findAll();

    List<Skin> findAllByIdIn(List<UUID> ids);

    List<Skin> findAllByChampionId(String championId);

    boolean existsByRiotSkinId(long riotSkinId);

    SkinPage search(String query, int page, int size);
}