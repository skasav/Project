package com.credit.bureau.creditscore.controller;

import com.credit.bureau.commons.dto.ApiResponseDTO;
import com.credit.bureau.creditscore.dto.CreditScoreRequestDTO;
import com.credit.bureau.creditscore.dto.CreditScoreResponseDTO;
import com.credit.bureau.creditscore.service.CreditScoreService;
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
@RequestMapping("/api/v1/credit-scores")
@Validated
@Tag(name = "Credit Score Management", description = "APIs for credit score calculation and retrieval")
public class CreditScoreController {

    @Autowired
    private CreditScoreService creditScoreService;

    @PostMapping("/calculate")
    @Operation(summary = "Calculate credit score", description = "Calculates credit score based on financial metrics")
    public ResponseEntity<ApiResponseDTO<CreditScoreResponseDTO>> calculateCreditScore(
            @Valid @RequestBody CreditScoreRequestDTO requestDTO) {
        log.info("Calculate credit score request for customer ID: {}", requestDTO.getCustomerId());

        CreditScoreResponseDTO scoreDTO = creditScoreService.calculateCreditScore(requestDTO);

        ApiResponseDTO<CreditScoreResponseDTO> response = ApiResponseDTO.<CreditScoreResponseDTO>builder()
                .success(true)
                .message("Credit score calculated successfully")
                .data(scoreDTO)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME))
                .build();

        return new ResponseEntity<>(response, HttpStatus.OK);
    }

    @GetMapping("/{customerId}")
    @Operation(summary = "Get credit score", description = "Retrieves current credit score for a customer")
    public ResponseEntity<ApiResponseDTO<CreditScoreResponseDTO>> getCreditScore(
            @PathVariable Long customerId) {
        log.info("Get credit score request for customer ID: {}", customerId);

        CreditScoreResponseDTO scoreDTO = creditScoreService.getCreditScore(customerId);

        ApiResponseDTO<CreditScoreResponseDTO> response = ApiResponseDTO.<CreditScoreResponseDTO>builder()
                .success(true)
                .message("Credit score retrieved successfully")
                .data(scoreDTO)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME))
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Service health check endpoint")
    public ResponseEntity<ApiResponseDTO<String>> health() {
        ApiResponseDTO<String> response = ApiResponseDTO.<String>builder()
                .success(true)
                .message("Credit Score Service is healthy")
                .data("OK")
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME))
                .build();
        return ResponseEntity.ok(response);
    }
}

