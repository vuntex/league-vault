package com.leaguevault.domain.repository;

import com.leaguevault.domain.model.Account;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AccountRepository {

    Account save(Account account);

    Optional<Account> findById(UUID id);

    List<Account> findAll();

    List<Account> findAllByUserId(UUID userId);

    Optional<Account> findByPuuid(String puuid);

    void deleteById(UUID id);

    boolean existsByIdAndUserId(UUID id, UUID userId);
}