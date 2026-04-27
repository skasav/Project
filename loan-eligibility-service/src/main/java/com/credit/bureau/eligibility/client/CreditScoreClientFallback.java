package com.credit.bureau.eligibility.client;

import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CreditScoreClientFallback implements CreditScoreClient {
    @Override
    public CreditScoreResponseDTO getCreditScore(Long customerId) {
        log.warn("Credit score service fallback triggered for customer: {}", customerId);
        return CreditScoreResponseDTO.builder()
                .customerId(customerId)
                .currentScore(600)
                .category("FAIR")
                .totalLoansActive(0)
                .totalOutstandingDebt(0.0)
                .paymentHistoryMonths(12)
                .debtToIncomeRatio(0.3)
                .build();
    }
}

