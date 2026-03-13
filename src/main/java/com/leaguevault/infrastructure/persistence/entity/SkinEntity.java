package com.leaguevault.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "skins")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SkinEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "riot_skin_id", nullable = false, unique = true)
    private long riotSkinId;

    @Column(name = "champion_id", nullable = false)
    private String championId;

    @Column(name = "champion_name", nullable = false)
    private String championName;

    @Column(name = "skin_name", nullable = false)
    private String skinName;

    @Column(name = "splash_url", nullable = false)
    private String splashUrl;

    @Column(name = "loading_url")
    private String loadingUrl;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}