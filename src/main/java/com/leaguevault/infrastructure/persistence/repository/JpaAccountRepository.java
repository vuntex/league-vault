package com.leaguevault.infrastructure.persistence.repository;

import com.leaguevault.infrastructure.persistence.entity.AccountEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.*;

public interface JpaAccountRepository extends JpaRepository<AccountEntity, UUID> {
    List<AccountEntity> findAllByUserId(UUID userId);

    Optional<AccountEntity> findByPuuid(String puuid);

    boolean existsByIdAndUserId(UUID id, UUID userId);

    boolean existsByPuuidAndUserId(String puuid, UUID userId);

    List<AccountEntity> findBySummonerNameIgnoreCaseAndTagLineIgnoreCase(
            String summonerName, String tagLine);
}