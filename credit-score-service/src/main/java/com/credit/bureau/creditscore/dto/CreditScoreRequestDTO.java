package com.credit.bureau.creditscore.dto;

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
public class CreditScoreRequestDTO {
    @NotNull(message = "Customer ID is required")
    @Min(value = 1, message = "Customer ID must be positive")
    private Long customerId;

    @NotNull(message = "Total loans active is required")
    @Min(value = 0, message = "Total loans active cannot be negative")
    private Integer totalLoansActive;

    @NotNull(message = "Total outstanding debt is required")
    @Min(value = 0, message = "Total outstanding debt cannot be negative")
    private Double totalOutstandingDebt;

    @NotNull(message = "Payment history months is required")
    @Min(value = 0, message = "Payment history months cannot be negative")
    private Integer paymentHistoryMonths;

    @NotNull(message = "Debt to income ratio is required")
    @Min(value = 0, message = "Debt to income ratio cannot be negative")
    private Double debtToIncomeRatio;
}

