package com.leaguevault.application.handler.account;

import com.leaguevault.application.bus.CommandHandler;
import com.leaguevault.application.command.DeleteAccountCommand;
import com.leaguevault.domain.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Component
@RequiredArgsConstructor
public class DeleteAccountHandler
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
