package com.credit.bureau.creditscore.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "credit_history", schema = "public")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditHistory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Long customerId;

    @Column(nullable = false)
    private Integer scoreAtTime;

    @Column(nullable = false)
    @Enumerated(EnumType.STRING)
    private CreditProfile.ScoreCategory categoryAtTime;

    @Column(nullable = false)
    private String changeReason;

    @Column(nullable = false, updatable = false)
    private LocalDateTime recordDate;

    @PrePersist
    protected void onCreate() {
        recordDate = LocalDateTime.now();
    }
}

