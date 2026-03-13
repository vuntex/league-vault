package com.leaguevault.application.handler.account;

import com.leaguevault.application.bus.QueryHandler;
import com.leaguevault.application.query.account.*;
import com.leaguevault.domain.model.Account;
import com.leaguevault.domain.repository.AccountRepository;
import com.leaguevault.infrastructure.config.RefreshConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Component
@RequiredArgsConstructor
public class GetRefreshCooldownHandler
        implements QueryHandler<GetRefreshCooldownQuery, RefreshCooldownStatus> {

    private final AccountRepository accountRepository;
    private final RefreshConfig refreshConfig;

    @Override
    @Transactional(readOnly = true)
    public RefreshCooldownStatus handle(GetRefreshCooldownQuery query) {
        Account account = accountRepository.findById(query.accountId())
                .orElseThrow(() -> new IllegalArgumentException("Account nicht gefunden"));

        if (!account.getUserId().equals(query.userId())) {
            throw new AccessDeniedException("Kein Zugriff auf diesen Account");
        }

        if (account.getRankLastUpdated() == null) {
            return RefreshCooldownStatus.available();
        }

        Instant cooldownEnd = account.getRankLastUpdated()
                .plusSeconds(refreshConfig.getCooldownMinutes() * 60L);

        if (Instant.now().isAfter(cooldownEnd)) {
            return RefreshCooldownStatus.available();
        }

        return RefreshCooldownStatus.cooldown(cooldownEnd);
    }
}
