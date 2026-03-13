package com.leaguevault.presentation.rest.controller;

import com.leaguevault.application.bus.CommandBus;
import com.leaguevault.application.command.auth.*;
import com.leaguevault.presentation.rest.dto.request.*;
import com.leaguevault.presentation.rest.dto.response.AuthResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/auth")
@RequiredArgsConstructor
public class AuthController {

    private final CommandBus commandBus;

    // ── POST /api/v1/auth/register ────────────────────────────────────────────

    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<AuthResponse> register(
            @Valid @RequestBody RegisterRequest request
    ) {
        AuthResult result = commandBus.dispatch(new RegisterCommand(
                request.username(),
                request.email(),
                request.password()
        ));

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(AuthResponse.of(result.accessToken(), result.username(), result.userId()));
    }

    // ── POST /api/v1/auth/login ───────────────────────────────────────────────

    @PostMapping("/login")
    public ResponseEntity<AuthResponse> login(
            @Valid @RequestBody LoginRequest request
    ) {
        AuthResult result = commandBus.dispatch(new LoginCommand(
                request.username(),
                request.password()
        ));

        return ResponseEntity.ok(
                AuthResponse.of(result.accessToken(), result.username(), result.userId())
        );
    }
}