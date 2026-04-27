package com.credit.bureau.creditscore.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "credit_profile", schema = "public")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditProfile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private Integer currentScore;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private ScoreCategory category;

    @Column(nullable = false)
    private Integer totalLoansActive;

    @Column(nullable = false)
    private Double totalOutstandingDebt;

    @Column(nullable = false)
    private Integer paymentHistoryMonths;

    @Column(nullable = false)
    private Double debtToIncomeRatio;

    @Column(nullable = false, updatable = false)
    private LocalDateTime profileCreatedDate;

    @Column(nullable = false)
    private LocalDateTime lastScoreUpdateDate;

    @PrePersist
    protected void onCreate() {
        profileCreatedDate = LocalDateTime.now();
        lastScoreUpdateDate = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        lastScoreUpdateDate = LocalDateTime.now();
    }

    public enum ScoreCategory {
        EXCELLENT, GOOD, FAIR, POOR, NO_HISTORY
    }
}

