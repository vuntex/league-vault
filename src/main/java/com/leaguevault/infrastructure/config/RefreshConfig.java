package com.leaguevault.infrastructure.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.context.annotation.Configuration;

@Getter
@Setter
@Configuration
@ConfigurationProperties(prefix = "league-vault.refresh")
public class RefreshConfig {

    /**
     * Minimale Zeit in Minuten zwischen zwei Rank-Refreshes pro Account.
     * Default: 15 Minuten.
     */
    private int cooldownMinutes = 15;
}
