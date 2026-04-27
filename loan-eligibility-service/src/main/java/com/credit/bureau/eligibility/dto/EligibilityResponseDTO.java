package com.credit.bureau.eligibility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EligibilityResponseDTO {
    private Long id;
    private Long customerId;
    private String status;
    private String decision;
    private String reason;
    private Double recommendedLoanAmount;
    private Double recommendedInterestRate;
    private LocalDateTime evaluationDate;
    private LocalDateTime lastUpdated;
}

