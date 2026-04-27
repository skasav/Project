package com.credit.bureau.eligibility.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Min;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class EligibilityCheckRequestDTO {
    @NotNull(message = "Customer ID is required")
    @Min(value = 1, message = "Customer ID must be positive")
    private Long customerId;

    @NotNull(message = "Loan amount is required")
    @Min(value = 10000, message = "Minimum loan amount is 10000")
    private Double loanAmount;

    @NotNull(message = "Loan term in months is required")
    @Min(value = 6, message = "Minimum loan term is 6 months")
    private Integer loanTermMonths;
}

