package com.leaguevault.application.handler.match;

import com.leaguevault.application.bus.CommandHandler;
import com.leaguevault.application.command.match.SyncMatchesCommand;
import com.leaguevault.domain.model.Account;
import com.leaguevault.domain.repository.AccountRepository;
import com.leaguevault.infrastructure.riot.client.RateLimitedRiotClient;
import com.leaguevault.infrastructure.riot.sync.MatchSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class SyncMatchesHandler
        implements CommandHandler<SyncMatchesCommand, Integer> {

    private final MatchSyncService matchSyncService;
    private final AccountRepository accountRepository;

    @Override
    public Integer handle(SyncMatchesCommand cmd) {
        Account account = accountRepository.findById(cmd.accountId())
                .orElseThrow(() -> new IllegalArgumentException("Account nicht gefunden"));

        if (!account.getUserId().equals(cmd.userId())) {
            throw new AccessDeniedException("Kein Zugriff auf diesen Account");
        }

        // HIGH-Prio: User hat den Account gerade aktiv geöffnet
        return matchSyncService.syncAccount(cmd.accountId(), RateLimitedRiotClient.Priority.HIGH);
    }
}
