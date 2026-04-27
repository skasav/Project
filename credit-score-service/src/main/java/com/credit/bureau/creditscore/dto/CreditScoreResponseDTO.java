package com.credit.bureau.creditscore.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CreditScoreResponseDTO {
    private Long id;
    private Long customerId;
    private Integer currentScore;
    private String category;
    private Integer totalLoansActive;
    private Double totalOutstandingDebt;
    private Integer paymentHistoryMonths;
    private Double debtToIncomeRatio;
    private LocalDateTime profileCreatedDate;
    private LocalDateTime lastScoreUpdateDate;
    private List<ScoreHistoryDTO> recentHistory;
}

