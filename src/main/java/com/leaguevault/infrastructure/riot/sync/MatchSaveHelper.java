package com.leaguevault.infrastructure.riot.sync;

import com.leaguevault.domain.model.Match;
import com.leaguevault.infrastructure.persistence.entity.MatchEntity;
import com.leaguevault.infrastructure.persistence.mapper.PersistenceMapper;
import com.leaguevault.infrastructure.persistence.repository.JpaMatchRepository;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class MatchSaveHelper {

    private final EntityManager em;
    private final JpaMatchRepository jpaMatchRepository;
    private final PersistenceMapper mapper;

    @Transactional
    public Match save(Match match) {
        if (jpaMatchRepository.existsByRiotMatchId(match.getRiotMatchId())) {
            log.debug("Match {} bereits vorhanden.", match.getRiotMatchId());
            return null;
        }
        try {
            MatchEntity entity = mapper.toEntity(match);
            em.persist(entity);
            em.flush();
            return mapper.toDomain(entity);
        } catch (Exception e) {
            log.debug("Match {} konnte nicht gespeichert werden: {}", match.getRiotMatchId(), e.getMessage());
            return null;
        }
    }
}
