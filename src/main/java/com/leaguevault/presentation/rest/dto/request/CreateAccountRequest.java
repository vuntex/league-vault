package com.leaguevault.presentation.rest.dto.request;

import jakarta.validation.constraints.*;

public record CreateAccountRequest(
        @NotBlank String summonerName,
        @NotBlank @Size(max = 5) String tagLine,
        @NotBlank String region,
        @NotBlank @Size(min = 6) String password
) {}