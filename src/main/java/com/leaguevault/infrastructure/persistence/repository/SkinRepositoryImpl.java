package com.leaguevault.infrastructure.persistence.repository;

import com.leaguevault.domain.model.Skin;
import com.leaguevault.domain.model.SkinPage;
import com.leaguevault.domain.repository.SkinRepository;
import com.leaguevault.infrastructure.persistence.mapper.PersistenceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Repository;
import org.springframework.util.StringUtils;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
class SkinRepositoryImpl implements SkinRepository {

    private final JpaSkinRepository jpa;
    private final PersistenceMapper mapper;

    @Override public Skin save(Skin skin) {
        return mapper.toDomain(jpa.save(mapper.toEntity(skin)));
    }
    @Override public Optional<Skin> findById(UUID id) {
        return jpa.findById(id).map(mapper::toDomain);
    }
    @Override public Optional<Skin> findByRiotSkinId(long riotSkinId) {
        return jpa.findByRiotSkinId(riotSkinId).map(mapper::toDomain);
    }
    @Override public List<Skin> findAll() {
        return jpa.findAll().stream().map(mapper::toDomain).toList();
    }
    @Override public List<Skin> findAllByIdIn(List<UUID> ids) {
        return jpa.findAllById(ids).stream().map(mapper::toDomain).toList();
    }
    @Override public List<Skin> findAllByChampionId(String championId) {
        return jpa.findAllByChampionId(championId).stream().map(mapper::toDomain).toList();
    }
    @Override public boolean existsByRiotSkinId(long riotSkinId) {
        return jpa.existsByRiotSkinId(riotSkinId);
    }

    @Override public SkinPage search(String query, int page, int size) {
        PageRequest pageable = PageRequest.of(page, size);
        Page<Skin> result = StringUtils.hasText(query)
                ? jpa.searchByNameOrChampion(query.trim(), pageable).map(mapper::toDomain)
                : jpa.findAllByOrderByChampionNameAscSkinNameAsc(pageable).map(mapper::toDomain);
        return new SkinPage(
                result.getContent(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }
}
