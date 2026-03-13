package com.leaguevault.presentation.rest.controller;

import com.leaguevault.domain.exception.AccountAlreadyExistsException;
import com.leaguevault.domain.exception.RefreshCooldownException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.*;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.time.Instant;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@RestControllerAdvice
public class GlobalExceptionHandler {

    // ── Validation Errors (400) ───────────────────────────────────────────────

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ProblemDetail handleValidation(MethodArgumentNotValidException ex) {
        Map<String, String> fieldErrors = ex.getBindingResult().getFieldErrors().stream()
                .collect(Collectors.toMap(
                        FieldError::getField,
                        fe -> fe.getDefaultMessage() != null ? fe.getDefaultMessage() : "Ungültig",
                        (a, b) -> a
                ));

        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("Validierungsfehler");
        problem.setType(URI.create("https://leaguevault.com/errors/validation"));
        problem.setProperty("errors", fieldErrors);
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    // ── Business Logic Errors (400) ───────────────────────────────────────────

    @ExceptionHandler(IllegalArgumentException.class)
    public ProblemDetail handleIllegalArgument(IllegalArgumentException ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.BAD_REQUEST);
        problem.setTitle("Ungültige Anfrage");
        problem.setDetail(ex.getMessage());
        problem.setType(URI.create("https://leaguevault.com/errors/bad-request"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    // ── Duplicate Account (409) ───────────────────────────────────────────────

    @ExceptionHandler(AccountAlreadyExistsException.class)
    public ProblemDetail handleAccountAlreadyExists(AccountAlreadyExistsException ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.CONFLICT);
        problem.setTitle("Account bereits vorhanden");
        problem.setDetail(ex.getMessage());
        problem.setType(URI.create("https://leaguevault.com/errors/account-already-exists"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }


    // ── Cooldown (429) ────────────────────────────────────────────────────────

    @ExceptionHandler(RefreshCooldownException.class)
    public ProblemDetail handleCooldown(RefreshCooldownException ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.TOO_MANY_REQUESTS);
        problem.setTitle("Cooldown aktiv");
        problem.setDetail("Rank-Refresh erst wieder in " + ex.getSecondsRemaining() + " Sekunden möglich");
        problem.setType(URI.create("https://leaguevault.com/errors/cooldown"));
        problem.setProperty("availableAt", ex.getAvailableAt().toString());
        problem.setProperty("secondsRemaining", ex.getSecondsRemaining());
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    // ── Auth Errors (401) ─────────────────────────────────────────────────────

    @ExceptionHandler(BadCredentialsException.class)
    public ProblemDetail handleBadCredentials(BadCredentialsException ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.UNAUTHORIZED);
        problem.setTitle("Authentifizierung fehlgeschlagen");
        problem.setDetail("Benutzername oder Passwort falsch");
        problem.setType(URI.create("https://leaguevault.com/errors/unauthorized"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    // ── Access Denied (403) ───────────────────────────────────────────────────

    @ExceptionHandler(AccessDeniedException.class)
    public ProblemDetail handleAccessDenied(AccessDeniedException ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.FORBIDDEN);
        problem.setTitle("Zugriff verweigert");
        problem.setDetail(ex.getMessage());
        problem.setType(URI.create("https://leaguevault.com/errors/forbidden"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    // ── Not Found (404) ───────────────────────────────────────────────────────

    @ExceptionHandler(jakarta.persistence.EntityNotFoundException.class)
    public ProblemDetail handleNotFound(jakarta.persistence.EntityNotFoundException ex) {
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.NOT_FOUND);
        problem.setTitle("Nicht gefunden");
        problem.setDetail(ex.getMessage());
        problem.setType(URI.create("https://leaguevault.com/errors/not-found"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    // ── Riot API Errors (502) ─────────────────────────────────────────────────

    @ExceptionHandler(org.springframework.web.reactive.function.client.WebClientResponseException.class)
    public ProblemDetail handleRiotApiError(
            org.springframework.web.reactive.function.client.WebClientResponseException ex
    ) {
        log.error("Riot API error: {} {}", ex.getStatusCode(), ex.getMessage());

        HttpStatus status = ex.getStatusCode().value() == 429
                ? HttpStatus.TOO_MANY_REQUESTS
                : HttpStatus.BAD_GATEWAY;

        ProblemDetail problem = ProblemDetail.forStatus(status);
        problem.setTitle("Riot API Fehler");
        problem.setDetail(status == HttpStatus.TOO_MANY_REQUESTS
                ? "Rate Limit erreicht – bitte kurz warten"
                : "Riot API nicht erreichbar");
        problem.setType(URI.create("https://leaguevault.com/errors/riot-api"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }

    // ── Catch-all (500) ───────────────────────────────────────────────────────

    @ExceptionHandler(Exception.class)
    public ProblemDetail handleGeneric(Exception ex) {
        log.error("Unhandled exception", ex);
        ProblemDetail problem = ProblemDetail.forStatus(HttpStatus.INTERNAL_SERVER_ERROR);
        problem.setTitle("Interner Serverfehler");
        problem.setDetail("Ein unerwarteter Fehler ist aufgetreten");
        problem.setType(URI.create("https://leaguevault.com/errors/internal"));
        problem.setProperty("timestamp", Instant.now());
        return problem;
    }
}