package com.leaguevault.application.handler.account;

import com.leaguevault.application.bus.CommandHandler;
import com.leaguevault.application.command.CreateAccountCommand;
import com.leaguevault.domain.exception.AccountAlreadyExistsException;
import com.leaguevault.domain.model.*;
import com.leaguevault.domain.repository.AccountRepository;
import com.leaguevault.infrastructure.riot.client.RiotApiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Component
@RequiredArgsConstructor
public class CreateAccountHandler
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
