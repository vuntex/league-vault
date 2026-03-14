package com.leaguevault.infrastructure.persistence.repository;

import com.leaguevault.domain.model.Match;
import com.leaguevault.domain.repository.MatchRepository;
import com.leaguevault.infrastructure.persistence.mapper.PersistenceMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Repository;

import java.time.Instant;
import java.util.*;

@Repository
@RequiredArgsConstructor
public class MatchRepositoryImpl implements MatchRepository {

    private final JpaMatchRepository jpa;
    private final PersistenceMapper mapper;

    @Override public Match save(Match match) {
        return mapper.toDomain(jpa.save(mapper.toEntity(match)));
    }
    @Override public Optional<Match> findById(UUID id) {
        return jpa.findById(id).map(mapper::toDomain);
    }
    @Override public boolean existsByRiotMatchId(String riotMatchId) {
        return jpa.existsByRiotMatchId(riotMatchId);
    }
    @Override public List<Match> findByAccountIdOrderByPlayedAtDesc(UUID accountId, int limit) {
        return jpa.findTopByAccountId(accountId, limit).stream().map(mapper::toDomain).toList();
    }
    @Override public List<Match> findByAccountIdAndPlayedAtBetween(UUID accountId, Instant from, Instant to) {
        return jpa.findByAccountIdAndPlayedAtBetween(accountId, from, to).stream().map(mapper::toDomain).toList();
    }
    @Override public Optional<Match> findLatestByAccountId(UUID accountId) {
        return jpa.findLatestByAccountId(accountId).map(mapper::toDomain);
    }
    @Override public List<Match> findRankedWithoutLpByAccountId(UUID accountId) {
        return jpa.findRankedWithoutLp(accountId).stream().map(mapper::toDomain).toList();
    }
    @Override public void updateLp(UUID matchId, int lpBefore, int lpAfter, int lpChange) {
        jpa.updateLp(matchId, lpBefore, lpAfter, lpChange);
    }
}
