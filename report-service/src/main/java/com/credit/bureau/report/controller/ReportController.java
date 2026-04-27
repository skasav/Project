package com.credit.bureau.report.controller;

import com.credit.bureau.commons.dto.ApiResponseDTO;
import com.credit.bureau.report.dto.ReportGenerationRequestDTO;
import com.credit.bureau.report.dto.ReportResponseDTO;
import com.credit.bureau.report.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@RestController
@RequestMapping("/api/v1/reports")
@Tag(name = "Credit Reports", description = "APIs for credit report generation and retrieval")
public class ReportController {

    @Autowired
    private ReportService reportService;

    @PostMapping("/generate")
    @Operation(summary = "Generate credit report", description = "Generates a comprehensive credit report for a customer")
    public ResponseEntity<ApiResponseDTO<ReportResponseDTO>> generateReport(
            @RequestBody ReportGenerationRequestDTO requestDTO) {
        log.info("Generate report request for customer: {}", requestDTO.getCustomerId());

        ReportResponseDTO report = reportService.generateReport(requestDTO);

        ApiResponseDTO<ReportResponseDTO> response = ApiResponseDTO.<ReportResponseDTO>builder()
                .success(true)
                .message("Report generated successfully")
                .data(report)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME))
                .build();

        return new ResponseEntity<>(response, HttpStatus.CREATED);
    }

    @GetMapping("/{reportId}")
    @Operation(summary = "Get credit report", description = "Retrieves a specific credit report by ID")
    public ResponseEntity<ApiResponseDTO<ReportResponseDTO>> getReport(
            @PathVariable Long reportId) {
        log.info("Get report request for ID: {}", reportId);

        ReportResponseDTO report = reportService.getReport(reportId);

        ApiResponseDTO<ReportResponseDTO> response = ApiResponseDTO.<ReportResponseDTO>builder()
                .success(true)
                .message("Report retrieved successfully")
                .data(report)
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME))
                .build();

        return ResponseEntity.ok(response);
    }

    @GetMapping("/health")
    @Operation(summary = "Health check", description = "Service health check endpoint")
    public ResponseEntity<ApiResponseDTO<String>> health() {
        ApiResponseDTO<String> response = ApiResponseDTO.<String>builder()
                .success(true)
                .message("Report Service is healthy")
                .data("OK")
                .timestamp(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME))
                .build();
        return ResponseEntity.ok(response);
    }
}

