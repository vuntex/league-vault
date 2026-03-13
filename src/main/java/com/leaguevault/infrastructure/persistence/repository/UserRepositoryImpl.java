package com.leaguevault.infrastructure.persistence.repository;

import com.leaguevault.domain.model.User;
import com.leaguevault.domain.repository.UserRepository;
import com.leaguevault.infrastructure.persistence.mapper.PersistenceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.UUID;

@Repository
@RequiredArgsConstructor
class UserRepositoryImpl implements UserRepository {

    private final JpaUserRepository jpa;
    private final PersistenceMapper mapper;

    @Override public User save(User user) {
        return mapper.toDomain(jpa.save(mapper.toEntity(user)));
    }
    @Override public Optional<User> findById(UUID id) {
        return jpa.findById(id).map(mapper::toDomain);
    }
    @Override public Optional<User> findByUsername(String username) {
        return jpa.findByUsername(username).map(mapper::toDomain);
    }
    @Override public Optional<User> findByEmail(String email) {
        return jpa.findByEmail(email).map(mapper::toDomain);
    }
    @Override public boolean existsByUsername(String username) {
        return jpa.existsByUsername(username);
    }
    @Override public boolean existsByEmail(String email) {
        return jpa.existsByEmail(email);
    }
}
