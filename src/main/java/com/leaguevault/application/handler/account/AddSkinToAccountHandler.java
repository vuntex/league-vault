package com.leaguevault.application.handler.account;

import com.leaguevault.application.bus.CommandHandler;
import com.leaguevault.application.command.AddSkinToAccountCommand;
import com.leaguevault.domain.model.Account;
import com.leaguevault.domain.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.HashSet;

@Component
@RequiredArgsConstructor
public class AddSkinToAccountHandler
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
