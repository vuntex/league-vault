package com.leaguevault.infrastructure.persistence.mapper;

import com.leaguevault.domain.model.*;
import com.leaguevault.infrastructure.persistence.entity.*;
import org.mapstruct.*;

import java.util.Set;
import java.util.UUID;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface PersistenceMapper {

    // ── Account ───────────────────────────────────────────────────────────────

    @Mapping(target = "rankInfo", expression = "java(toRankInfo(entity))")
    @Mapping(target = "skinIds", expression = "java(toSkinIds(entity))")
    Account toDomain(AccountEntity entity);

    @Mapping(target = "rankTier",     source = "rankInfo.tier")
    @Mapping(target = "rankDivision", source = "rankInfo.division")
    @Mapping(target = "leaguePoints", source = "rankInfo.leaguePoints")
    @Mapping(target = "wins",         source = "rankInfo.wins")
    @Mapping(target = "losses",       source = "rankInfo.losses")
    @Mapping(target = "skins",        ignore = true)   // Skins werden separat verwaltet
    AccountEntity toEntity(Account domain);

    default RankInfo toRankInfo(AccountEntity entity) {
        return RankInfo.builder()
                .tier(entity.getRankTier())
                .division(entity.getRankDivision())
                .leaguePoints(entity.getLeaguePoints())
                .wins(entity.getWins())
                .losses(entity.getLosses())
                .build();
    }

    default Set<UUID> toSkinIds(AccountEntity entity) {
        if (entity.getSkins() == null) return Set.of();
        return entity.getSkins().stream()
                .map(SkinEntity::getId)
                .collect(Collectors.toSet());
    }

    // ── Skin ──────────────────────────────────────────────────────────────────

    Skin toDomain(SkinEntity entity);

    SkinEntity toEntity(Skin domain);

    // ── User ──────────────────────────────────────────────────────────────────

    User toDomain(UserEntity entity);

    UserEntity toEntity(User domain);

    // ── Match ─────────────────────────────────────────────────────────────────

    Match toDomain(MatchEntity entity);

    MatchEntity toEntity(Match domain);

    // ── RankSnapshot ──────────────────────────────────────────────────────────

    RankSnapshot toDomain(RankSnapshotEntity entity);

    RankSnapshotEntity toEntity(RankSnapshot domain);
}