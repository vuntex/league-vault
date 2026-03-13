package com.leaguevault.presentation.rest.controller;

import com.leaguevault.application.bus.CommandBus;
import com.leaguevault.application.bus.QueryBus;
import com.leaguevault.application.command.*;
import com.leaguevault.application.query.account.*;
import com.leaguevault.domain.model.Account;
import com.leaguevault.infrastructure.security.CurrentUser;
import com.leaguevault.presentation.rest.dto.request.*;
import com.leaguevault.presentation.rest.dto.response.*;
import com.leaguevault.presentation.rest.dto.response.AccountIdResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
public class AccountController {

    private final CommandBus commandBus;
    private final QueryBus queryBus;

    // ── GET /api/v1/accounts ──────────────────────────────────────────────────

    @GetMapping
    public ResponseEntity<AccountListResponse> getAccounts(
            @AuthenticationPrincipal CurrentUser currentUser
    ) {
        List<Account> accounts = queryBus.dispatch(
                new GetAccountsByUserQuery(currentUser.id())
        );
        List<AccountResponse> responses = accounts.stream()
                .map(AccountResponse::from)
                .toList();
        return ResponseEntity.ok(new AccountListResponse(responses));
    }

    // ── GET /api/v1/accounts/{id} ─────────────────────────────────────────────

    @GetMapping("/{id}")
    public ResponseEntity<AccountResponse> getAccount(
            @PathVariable UUID id,
            @AuthenticationPrincipal CurrentUser currentUser
    ) {
        Account account = queryBus.dispatch(
                new GetAccountByIdQuery(id, currentUser.id())
        );
        return ResponseEntity.ok(AccountResponse.from(account));
    }

    // ── POST /api/v1/accounts ─────────────────────────────────────────────────

    @PostMapping
    public ResponseEntity<AccountIdResponse> createAccount(
            @Valid @RequestBody CreateAccountRequest request,
            @AuthenticationPrincipal CurrentUser currentUser
    ) {
        UUID accountId = commandBus.dispatch(new CreateAccountCommand(
                currentUser.id(),
                request.summonerName(),
                request.tagLine(),
                request.region(),
                request.password()
        ));
        return ResponseEntity
                .created(URI.create("/api/v1/accounts/" + accountId))
                .body(new AccountIdResponse(accountId));
    }

    // ── DELETE /api/v1/accounts/{id} ──────────────────────────────────────────

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteAccount(
            @PathVariable UUID id,
            @AuthenticationPrincipal CurrentUser currentUser
    ) {
        commandBus.dispatch(new DeleteAccountCommand(id, currentUser.id()));
    }

    // ── POST /api/v1/accounts/{id}/refresh ───────────────────────────────────

    @PostMapping("/{id}/refresh")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void refreshRank(
            @PathVariable UUID id,
            @AuthenticationPrincipal CurrentUser currentUser
    ) {
        commandBus.dispatch(new RefreshAccountRankCommand(id, currentUser.id()));
    }

    // ── GET /api/v1/accounts/{id}/refresh/cooldown ────────────────────────────

    @GetMapping("/{id}/refresh/cooldown")
    public ResponseEntity<RefreshCooldownStatus> getCooldown(
            @PathVariable UUID id,
            @AuthenticationPrincipal CurrentUser currentUser
    ) {
        RefreshCooldownStatus status = queryBus.dispatch(
                new GetRefreshCooldownQuery(id, currentUser.id())
        );
        return ResponseEntity.ok(status);
    }

    // ── POST /api/v1/accounts/{id}/skins ─────────────────────────────────────

    @PostMapping("/{id}/skins")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void addSkin(
            @PathVariable UUID id,
            @Valid @RequestBody AddSkinRequest request,
            @AuthenticationPrincipal CurrentUser currentUser
    ) {
        commandBus.dispatch(new AddSkinToAccountCommand(
                id,
                UUID.fromString(request.skinId()),
                currentUser.id()
        ));
    }

    // ── DELETE /api/v1/accounts/{id}/skins/{skinId} ───────────────────────────

    @DeleteMapping("/{id}/skins/{skinId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void removeSkin(
            @PathVariable UUID id,
            @PathVariable UUID skinId,
            @AuthenticationPrincipal CurrentUser currentUser
    ) {
        commandBus.dispatch(new RemoveSkinFromAccountCommand(
                id, skinId, currentUser.id()
        ));
    }
}
