package com.leaguevault.infrastructure.persistence.entity;

import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "rank_snapshots", indexes = {
        @Index(name = "idx_snapshots_account_recorded",
                columnList = "account_id, recorded_at")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class RankSnapshotEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(name = "account_id", nullable = false)
    private UUID accountId;

    @Column(name = "tier", nullable = false, length = 20)
    private String tier;

    @Column(name = "division", length = 5)
    private String division;

    @Column(name = "lp", nullable = false)
    private int lp;

    @Column(name = "wins", nullable = false)
    private int wins;

    @Column(name = "losses", nullable = false)
    private int losses;

    @Column(name = "recorded_at", nullable = false)
    private Instant recordedAt;
}