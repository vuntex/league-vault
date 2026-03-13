package com.leaguevault.infrastructure.scheduler;

import com.leaguevault.application.bus.CommandBus;
import com.leaguevault.application.command.RefreshAccountRankCommand;
import com.leaguevault.domain.model.Account;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
@RequiredArgsConstructor
public class AccountRankRefresher {

    private final CommandBus commandBus;

    public void refresh(Account account) {
        commandBus.dispatch(new RefreshAccountRankCommand(account.getId(), account.getUserId()));
        log.debug("Rank-Scheduler: Refresh dispatched für Account={}", account.getId());
    }
}
