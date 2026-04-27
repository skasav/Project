package com.credit.bureau.eligibility.client;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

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
}

