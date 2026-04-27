package com.credit.bureau.report.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "credit_report", schema = "public")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditReport {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long customerId;

    @Column(columnDefinition = "TEXT")
    private String reportContent;

    @Column(nullable = false)
    private Integer creditScore;

    @Column(nullable = false)
    private String eligibilityStatus;

    @Column(nullable = false, updatable = false)
    private LocalDateTime generatedDate;

    @Column(nullable = false)
    private LocalDateTime lastUpdated;

    @PrePersist
    protected void onCreate() {
        generatedDate = LocalDateTime.now();
        lastUpdated = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        lastUpdated = LocalDateTime.now();
    }
}

