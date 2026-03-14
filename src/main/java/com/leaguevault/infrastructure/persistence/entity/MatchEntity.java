package com.leaguevault.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "matches", indexes = {
        @Index(name = "idx_matches_account_id",   columnList = "account_id"),
        @Index(name = "idx_matches_played_at",    columnList = "played_at"),
        @Index(name = "idx_matches_riot_match_id", columnList = "riot_match_id", unique = true)
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class MatchEntity {

    @Id
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Column(name = "riot_match_id", nullable = false, unique = true, length = 30)
    private String riotMatchId;

    @Column(name = "queue_id", nullable = false)
    private int queueId;

    @Column(name = "win", nullable = false)
    private boolean win;

    @Column(name = "remake", nullable = false)
    private boolean remake;

    @Column(name = "champion", nullable = false, length = 60)
    private String champion;

    @Column(name = "position", length = 10)
    private String position;

    @Column(name = "kills")
    private int kills;

    @Column(name = "deaths")
    private int deaths;

    @Column(name = "assists")
    private int assists;

    @Column(name = "damage_dealt")
    private int damageDealt;

    @Column(name = "vision_score")
    private int visionScore;

    @Column(name = "gold_earned")
    private int goldEarned;

    @Column(name = "cs_total")
    private int csTotal;

    @Column(name = "duration_seconds")
    private int durationSeconds;

    // LP-Tracking — wird nachträglich durch Snapshot-Abgleich befüllt
    @Column(name = "lp_before")
    private Integer lpBefore;

    @Column(name = "lp_after")
    private Integer lpAfter;

    @Column(name = "lp_change")
    private Integer lpChange;

    @Column(name = "played_at", nullable = false)
    private Instant playedAt;

    @CreationTimestamp
    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;
}