package com.leaguevault.domain.model;

import lombok.Builder;
import lombok.Getter;

import java.time.Instant;
import java.util.UUID;

@Getter
@Builder
public class User {

    private final UUID id;
    private final String username;
    private final String email;
    private final String passwordHash;
    private final Instant createdAt;
    private final Instant updatedAt;
}