package com.leaguevault.application.handler.account;

import com.leaguevault.application.bus.CommandHandler;
import com.leaguevault.application.command.*;
import com.leaguevault.domain.exception.AccountAlreadyExistsException;
import com.leaguevault.domain.exception.RefreshCooldownException;
import com.leaguevault.domain.model.Account;
import com.leaguevault.domain.model.RankInfo;
import com.leaguevault.domain.repository.AccountRepository;
import com.leaguevault.domain.repository.SkinRepository;
import com.leaguevault.infrastructure.riot.client.RiotApiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;
import java.util.UUID;

@Slf4j
public final class AccountCommandHandlers {

    private AccountCommandHandlers() {}

    // ── CreateAccount ─────────────────────────────────────────────────────────

    @Component
    @RequiredArgsConstructor
    public static class CreateAccountHandler
            implements CommandHandler<CreateAccountCommand, UUID> {

        private final AccountRepository accountRepository;
        private final RiotApiClient riotApiClient;
        private final PasswordEncoder passwordEncoder;

        @Override
        @Transactional
        public UUID handle(CreateAccountCommand cmd) {
            log.info("Creating account for user={} summoner={}", cmd.userId(), cmd.summonerName());

            // Riot Account auflösen (PUUID holen)
            var riotAccount = riotApiClient
                    .getAccountByRiotId(cmd.summonerName(), cmd.tagLine(), cmd.region())
                    .block();

            // Duplikat-Prüfung anhand PUUID
            if (riotAccount != null && accountRepository.findByPuuid(riotAccount.puuid()).isPresent()) {
                throw new AccountAlreadyExistsException(cmd.summonerName(), cmd.tagLine());
            }

            var account = Account.builder()
                    .userId(cmd.userId())
                    .summonerName(cmd.summonerName())
                    .tagLine(cmd.tagLine())
                    .region(cmd.region().toUpperCase())
                    .puuid(riotAccount != null ? riotAccount.puuid() : null)
                    .encryptedPassword(passwordEncoder.encode(cmd.rawPassword()))
                    .rankInfo(RankInfo.builder()
                            .tier("UNRANKED").division("").leaguePoints(0)
                            .wins(0).losses(0).build())
                    .skinIds(new HashSet<>())
                    .build();

            Account saved = accountRepository.save(account);
            return saved.getId();
        }
    }

    // ── DeleteAccount ─────────────────────────────────────────────────────────

    @Component
    @RequiredArgsConstructor
    public static class DeleteAccountHandler
            implements CommandHandler<DeleteAccountCommand, Void> {

        private final AccountRepository accountRepository;

        @Override
        @Transactional
        public Void handle(DeleteAccountCommand cmd) {
            if (!accountRepository.existsByIdAndUserId(cmd.accountId(), cmd.userId())) {
                throw new AccessDeniedException("Account nicht gefunden oder kein Zugriff");
            }
            accountRepository.deleteById(cmd.accountId());
            log.info("Deleted account={}", cmd.accountId());
            return null;
        }
    }

    // ── RefreshRank ───────────────────────────────────────────────────────────

    @Component
    @RequiredArgsConstructor
    public static class RefreshAccountRankHandler
            implements CommandHandler<RefreshAccountRankCommand, Void> {

        private final AccountRepository accountRepository;
        private final RiotApiClient riotApiClient;
        private final com.leaguevault.infrastructure.config.RefreshConfig refreshConfig;

        @Override
        @Transactional
        public Void handle(RefreshAccountRankCommand cmd) {
            Account account = accountRepository.findById(cmd.accountId())
                    .orElseThrow(() -> new IllegalArgumentException("Account nicht gefunden"));

            if (!account.getUserId().equals(cmd.userId())) {
                throw new AccessDeniedException("Kein Zugriff auf diesen Account");
            }

            // ── Cooldown prüfen ───────────────────────────────────────────────
            if (account.getRankLastUpdated() != null) {
                Instant cooldownEnd = account.getRankLastUpdated()
                        .plusSeconds(refreshConfig.getCooldownMinutes() * 60L);
                if (Instant.now().isBefore(cooldownEnd)) {
                    throw new RefreshCooldownException(cooldownEnd);
                }
            }

            // ── Summoner-ID nachladen falls noch nicht vorhanden ──────────────
            String summonerId = account.getSummonerId();
            int profileIconId = account.getProfileIconId();
            int summonerLevel = account.getSummonerLevel();

            if (summonerId == null || summonerId.isBlank()) {
                var summoner = riotApiClient
                        .getSummonerByPuuid(account.getPuuid(), account.getRegion())
                        .block();
                if (summoner != null) {
                    summonerId    = summoner.id();
                    profileIconId = summoner.profileIconId();
                    summonerLevel = summoner.summonerLevel();
                }
            }

            // ── Rank-Daten von Riot holen ─────────────────────────────────────
            RankInfo updatedRank = account.getRankInfo(); // Fallback: bestehender Rank

            if (account.getPuuid() != null) {
                var entries = riotApiClient
                        .getLeagueEntries(account.getPuuid(), account.getRegion())
                        .block();

                if (entries != null) {
                    // Solo/Duo Queue bevorzugen, Flex als Fallback
                    var entry = entries.stream()
                            .filter(e -> "RANKED_SOLO_5x5".equals(e.queueType()))
                            .findFirst()
                            .or(() -> entries.stream()
                                    .filter(e -> "RANKED_FLEX_SR".equals(e.queueType()))
                                    .findFirst())
                            .orElse(null);

                    if (entry != null) {
                        updatedRank = RankInfo.builder()
                                .tier(entry.tier())
                                .division(entry.rank())
                                .leaguePoints(entry.leaguePoints())
                                .wins(entry.wins())
                                .losses(entry.losses())
                                .build();
                    } else {
                        // Unranked
                        updatedRank = RankInfo.builder()
                                .tier("UNRANKED").division("")
                                .leaguePoints(0).wins(0).losses(0)
                                .build();
                    }
                }
            }

            accountRepository.save(account
                    .withSummonerId(summonerId)
                    .withSummonerLevel(summonerLevel)
                    .withProfileIconId(profileIconId)
                    .withRankInfo(updatedRank)
                    .withRankLastUpdated(Instant.now())
                    .withUpdatedAt(Instant.now()));

            log.info("Refreshed rank for account={} → {}", cmd.accountId(), updatedRank.getFullRank());
            return null;
        }
    }

    // ── AddSkin ───────────────────────────────────────────────────────────────

    @Component
    @RequiredArgsConstructor
    public static class AddSkinToAccountHandler
            implements CommandHandler<AddSkinToAccountCommand, Void> {

        private final AccountRepository accountRepository;
        private final SkinRepository skinRepository;

        @Override
        @Transactional
        public Void handle(AddSkinToAccountCommand cmd) {
            Account account = accountRepository.findById(cmd.accountId())
                    .orElseThrow(() -> new IllegalArgumentException("Account nicht gefunden"));

            if (!account.getUserId().equals(cmd.userId())) {
                throw new AccessDeniedException("Kein Zugriff");
            }

            skinRepository.findById(cmd.skinId())
                    .orElseThrow(() -> new IllegalArgumentException("Skin nicht gefunden"));

            var updatedSkins = new HashSet<>(account.getSkinIds());
            updatedSkins.add(cmd.skinId());

            accountRepository.save(account
                    .withSkinIds(updatedSkins)
                    .withUpdatedAt(Instant.now()));
            return null;
        }
    }

    // ── RemoveSkin ────────────────────────────────────────────────────────────

    @Component
    @RequiredArgsConstructor
    public static class RemoveSkinFromAccountHandler
            implements CommandHandler<RemoveSkinFromAccountCommand, Void> {

        private final AccountRepository accountRepository;

        @Override
        @Transactional
        public Void handle(RemoveSkinFromAccountCommand cmd) {
            Account account = accountRepository.findById(cmd.accountId())
                    .orElseThrow(() -> new IllegalArgumentException("Account nicht gefunden"));

            if (!account.getUserId().equals(cmd.userId())) {
                throw new AccessDeniedException("Kein Zugriff");
            }

            var updatedSkins = new HashSet<>(account.getSkinIds());
            updatedSkins.remove(cmd.skinId());

            accountRepository.save(account
                    .withSkinIds(updatedSkins)
                    .withUpdatedAt(Instant.now()));
            return null;
        }
    }
}