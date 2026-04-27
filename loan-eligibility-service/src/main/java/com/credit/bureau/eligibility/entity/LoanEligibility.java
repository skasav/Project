package com.credit.bureau.eligibility.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "loan_eligibility", schema = "public")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LoanEligibility {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private EligibilityStatus status;

    @Column(nullable = false)
    private String decision;

    @Column(nullable = false)
    private String reason;

    @Column(nullable = false)
    private Double recommendedLoanAmount;

    @Column(nullable = false)
    private Double recommendedInterestRate;

    @Column(nullable = false, updatable = false)
    private LocalDateTime evaluationDate;

    @Column(nullable = false)
    private LocalDateTime lastUpdated;

    @PrePersist
    protected void onCreate() {
        evaluationDate = LocalDateTime.now();
        lastUpdated = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        lastUpdated = LocalDateTime.now();
    }

    public enum EligibilityStatus {
        APPROVED, REJECTED, UNDER_REVIEW
    }
}

