package com.leaguevault.presentation.rest.dto.request;

import jakarta.validation.constraints.NotBlank;

public record AddSkinRequest(
        @NotBlank String skinId
) {}
