package com.leaguevault.application.handler.account;

import com.leaguevault.application.bus.CommandHandler;
import com.leaguevault.application.command.RemoveSkinFromAccountCommand;
import com.leaguevault.domain.model.Account;
import com.leaguevault.domain.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;

@Component
@RequiredArgsConstructor
public class RemoveSkinFromAccountHandler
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
