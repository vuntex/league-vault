package com.leaguevault.infrastructure.persistence.repository;

import com.leaguevault.domain.model.Account;
import com.leaguevault.domain.repository.AccountRepository;
import com.leaguevault.infrastructure.persistence.entity.AccountEntity;
import com.leaguevault.infrastructure.persistence.entity.SkinEntity;
import com.leaguevault.infrastructure.persistence.mapper.PersistenceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
class AccountRepositoryImpl implements AccountRepository {

    private final JpaAccountRepository jpa;
    private final JpaSkinRepository jpaSkin;
    private final PersistenceMapper mapper;

    @Override
    @Transactional
    public Account save(Account account) {
        AccountEntity entity = mapper.toEntity(account);

        // skinIds → SkinEntity-Referenzen auflösen und in die Entity schreiben
        if (account.getSkinIds() != null && !account.getSkinIds().isEmpty()) {
            List<SkinEntity> skins = jpaSkin.findAllById(account.getSkinIds());
            entity.setSkins(new HashSet<>(skins));
        }

        return mapper.toDomain(jpa.save(entity));
    }

    @Override
    @Transactional(readOnly = true)
    public Optional<Account> findById(UUID id) {
        return jpa.findById(id).map(mapper::toDomain);
    }

    @Override
    @Transactional(readOnly = true)
    public List<Account> findAll() {
        return jpa.findAll().stream().map(mapper::toDomain).toList();
    }
    @Override
    @Transactional(readOnly = true)
    public List<Account> findAllByUserId(UUID userId) {
        return jpa.findAllByUserId(userId).stream().map(mapper::toDomain).toList();
    }
    @Override
    @Transactional(readOnly = true)
    public Optional<Account> findByPuuid(String puuid) {
        return jpa.findByPuuid(puuid).map(mapper::toDomain);
    }
    @Override public void deleteById(UUID id) {
        jpa.deleteById(id);
    }

    @Override public boolean existsByIdAndUserId(UUID id, UUID userId) {
        return jpa.existsByIdAndUserId(id, userId);
    }
}
