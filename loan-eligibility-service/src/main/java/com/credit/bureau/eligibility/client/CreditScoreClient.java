package com.credit.bureau.eligibility.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "credit-score-service", fallback = CreditScoreClientFallback.class)
public interface CreditScoreClient {
    @GetMapping("/api/v1/credit-scores/{customerId}")
    CreditScoreResponseDTO getCreditScore(@PathVariable Long customerId);
}

