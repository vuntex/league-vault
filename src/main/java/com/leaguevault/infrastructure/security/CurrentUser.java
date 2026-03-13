package com.leaguevault.infrastructure.security;

import java.util.UUID;

public record CurrentUser(UUID id, String username) {}