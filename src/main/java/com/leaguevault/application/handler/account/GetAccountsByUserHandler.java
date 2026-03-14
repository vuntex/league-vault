package com.leaguevault.application.handler.account;

import com.leaguevault.application.bus.QueryHandler;
import com.leaguevault.application.query.account.GetAccountsByUserQuery;
import com.leaguevault.domain.model.Account;
import com.leaguevault.domain.repository.AccountRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Component
@RequiredArgsConstructor
public class GetAccountsByUserHandler
        implements QueryHandler<GetAccountsByUserQuery, List<Account>> {

    private final AccountRepository accountRepository;

    @Override
    @Transactional(readOnly = true)
    public List<Account> handle(GetAccountsByUserQuery query) {
        return accountRepository.findAllByUserId(query.userId());
    }
}
