package com.leaguevault.application.handler.account;

import com.leaguevault.application.bus.QueryHandler;
import com.leaguevault.application.query.account.GetAccountByIdQuery;
import com.leaguevault.domain.model.Account;
import com.leaguevault.domain.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

@Component
@RequiredArgsConstructor
public class GetAccountByIdHandler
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
