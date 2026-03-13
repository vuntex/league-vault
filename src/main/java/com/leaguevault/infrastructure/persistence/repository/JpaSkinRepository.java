 package com.leaguevault.infrastructure.persistence.repository;

import com.leaguevault.infrastructure.persistence.entity.SkinEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.*;

public interface JpaSkinRepository extends JpaRepository<SkinEntity, UUID> {
    Optional<SkinEntity> findByRiotSkinId(long riotSkinId);

    List<SkinEntity> findAllByChampionId(String championId);

    boolean existsByRiotSkinId(long riotSkinId);

    @Query("""
            SELECT s FROM SkinEntity s
            WHERE LOWER(s.skinName) LIKE LOWER(CONCAT('%', :query, '%'))
               OR LOWER(s.championName) LIKE LOWER(CONCAT('%', :query, '%'))
            ORDER BY s.championName, s.skinName
            """)
    Page<SkinEntity> searchByNameOrChampion(@Param("query") String query, Pageable pageable);

    Page<SkinEntity> findAllByOrderByChampionNameAscSkinNameAsc(Pageable pageable);
}
