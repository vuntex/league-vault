package com.leaguevault.presentation.rest.dto.request;

import jakarta.validation.constraints.*;

public record RegisterRequest(
        @NotBlank @Size(min = 3, max = 50)
        String username,

        @NotBlank @Email
        String email,

        @NotBlank @Size(min = 8, message = "Passwort muss mindestens 8 Zeichen haben")
        String password
) {
}
