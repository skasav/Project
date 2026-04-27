package com.credit.bureau.eligibility.controller;

import com.credit.bureau.commons.dto.ApiResponseDTO;
import com.credit.bureau.eligibility.dto.EligibilityCheckRequestDTO;
import com.credit.bureau.eligibility.dto.EligibilityResponseDTO;
import com.credit.bureau.eligibility.service.LoanEligibilityService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import jakarta.validation.Valid;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@RestController
@RequestMapping("/api/v1/eligibility")
@Validated
@Tag(name = "Loan Eligibility", description = "APIs for checking loan eligibility")
public class EligibilityController {

    @Autowired
    private LoanEligibilityService eligibilityService;

    @PostMapping("/check")
    @Operation(summary = "Check loan eligibility", description = "Checks if a customer is eligible for a loan")
    public ResponseEntity<ApiResponseDTO<EligibilityResponseDTO>> checkEligibility(
            @Valid @RequestBody EligibilityCheckRequestDTO requestDTO) {
        log.info("Check eligibility request for customer: {}", requestDTO.getCustomerId());

        EligibilityResponseDTO response = eligibilityService.checkEligibility(requestDTO);

        ApiResponseDTO<EligibilityResponseDTO> apiResponse = ApiResponseDTO.<EligibilityResponseDTO>builder()
                .success(true)
                .message("Eligibility check completed")
                .data(response)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME))
                .build();

        return new ResponseEntity<>(apiResponse, HttpStatus.OK);
    }

    @GetMapping("/{customerId}")
    @Operation(summary = "Get eligibility", description = "Retrieves eligibility status for a customer")
    public ResponseEntity<ApiResponseDTO<EligibilityResponseDTO>> getEligibility(
            @PathVariable Long customerId) {
        log.info("Get eligibility request for customer: {}", customerId);

        EligibilityResponseDTO response = eligibilityService.getEligibility(customerId);

        ApiResponseDTO<EligibilityResponseDTO> apiResponse = ApiResponseDTO.<EligibilityResponseDTO>builder()
                .success(true)
                .message("Eligibility retrieved successfully")
                .data(response)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME))
                .build();

        return ResponseEntity.ok(apiResponse);
    }

    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Service health check endpoint")
    public ResponseEntity<ApiResponseDTO<String>> health() {
        ApiResponseDTO<String> response = ApiResponseDTO.<String>builder()
                .success(true)
                .message("Loan Eligibility Service is healthy")
                .data("OK")
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME))
                .build();
        return ResponseEntity.ok(response);
    }
}

