package com.leaguevault.application.handler.account;

import com.leaguevault.application.bus.QueryHandler;
import com.leaguevault.application.query.account.*;
import com.leaguevault.domain.model.Account;
import com.leaguevault.domain.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

public final class AccountQueryHandlers {

    private AccountQueryHandlers() {}

    // ── GetAccountsByUser ─────────────────────────────────────────────────────

    @Component
    @RequiredArgsConstructor
    public static class GetAccountsByUserHandler
            implements QueryHandler<GetAccountsByUserQuery, List<Account>> {

        private final AccountRepository accountRepository;

        @Override
        @Transactional(readOnly = true)
        public List<Account> handle(GetAccountsByUserQuery query) {
            return accountRepository.findAllByUserId(query.userId());
        }
    }

    // ── GetAccountById ────────────────────────────────────────────────────────

    @Component
    @RequiredArgsConstructor
    public static class GetAccountByIdHandler
            implements QueryHandler<GetAccountByIdQuery, Account> {

        private final AccountRepository accountRepository;

        @Override
        @Transactional(readOnly = true)
        public Account handle(GetAccountByIdQuery query) {
            Account account = accountRepository.findById(query.accountId())
                    .orElseThrow(() -> new IllegalArgumentException("Account nicht gefunden"));

            if (!account.getUserId().equals(query.userId())) {
                throw new AccessDeniedException("Kein Zugriff auf diesen Account");
            }

            return account;
        }
    }
}