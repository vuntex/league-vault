package com.leaguevault.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "lol_accounts")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AccountEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "user_id", nullable = false)
    private UUID userId;

    // ── Riot Identity ─────────────────────────────────────────────────────────
    @Column(name = "summoner_name", nullable = false)
    private String summonerName;

    @Column(name = "tag_line", nullable = false)
    private String tagLine;

    @Column(name = "region", nullable = false)
    private String region;

    @Column(name = "puuid", unique = true)
    private String puuid;

    @Column(name = "summoner_id")
    private String summonerId;

    @Column(name = "account_id_riot")
    private String accountIdRiot;

    // ── Credentials ───────────────────────────────────────────────────────────
    @Column(name = "encrypted_password", nullable = false)
    private String encryptedPassword;

    // ── Rank (embedded Value Object) ──────────────────────────────────────────
    @Column(name = "rank_tier")
    private String rankTier;

    @Column(name = "rank_division")
    private String rankDivision;

    @Column(name = "league_points")
    private int leaguePoints;

    @Column(name = "wins")
    private int wins;

    @Column(name = "losses")
    private int losses;

    @Column(name = "summoner_level")
    private int summonerLevel;

    @Column(name = "profile_icon_id")
    private int profileIconId;

    @Column(name = "rank_last_updated")
    private Instant rankLastUpdated;

    // ── Skins (Join Table) ────────────────────────────────────────────────────
    @ManyToMany(fetch = FetchType.LAZY)
    @JoinTable(
            name = "account_skins",
            joinColumns = @JoinColumn(name = "account_id"),
            inverseJoinColumns = @JoinColumn(name = "skin_id")
    )
    @Builder.Default
    private Set<SkinEntity> skins = new HashSet<>();

    // ── Timestamps ────────────────────────────────────────────────────────────
    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;
}