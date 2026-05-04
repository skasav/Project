package com.credit.bureau.report.service;

import com.credit.bureau.commons.exception.ReportGenerationException;
import com.credit.bureau.report.client.CustomerClient;
import com.credit.bureau.report.client.CustomerResponseDTO;
import com.credit.bureau.report.client.CreditScoreClient;
import com.credit.bureau.report.client.CreditScoreResponseDTO;
import com.credit.bureau.report.dto.ReportGenerationRequestDTO;
import com.credit.bureau.report.dto.ReportResponseDTO;
import com.credit.bureau.report.entity.CreditReport;
import com.credit.bureau.report.repository.CreditReportRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import io.micrometer.core.instrument.Timer;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Slf4j
@Service
@Transactional
public class ReportService {

    @Autowired
    private CreditReportRepository reportRepository;

    @Autowired
    private CustomerClient customerClient;

    @Autowired
    private CreditScoreClient creditScoreClient;

    private final Counter reportsGenerated;
    private final Counter reportErrors;
    private final Timer reportGenerationTimer;

    public ReportService(MeterRegistry registry) {
        this.reportsGenerated = Counter.builder("reports_generated_total")
                .description("Total number of credit reports generated")
                .register(registry);
        this.reportErrors = Counter.builder("report_generation_errors_total")
                .description("Total number of report generation errors")
                .register(registry);
        this.reportGenerationTimer = Timer.builder("report_generation_duration_seconds")
                .description("Time taken to generate a credit report")
                .register(registry);
    }

    public ReportResponseDTO generateReport(ReportGenerationRequestDTO requestDTO) {
        log.info("Generating credit report for customer: {}", requestDTO.getCustomerId());

        return reportGenerationTimer.record(() -> {
            try {
                var customer = customerClient.getCustomer(requestDTO.getCustomerId());
                var creditScore = creditScoreClient.getCreditScore(requestDTO.getCustomerId());

                String reportContent = buildReportContent(customer, creditScore);

                CreditReport report = CreditReport.builder()
                        .customerId(requestDTO.getCustomerId())
                        .reportContent(reportContent)
                        .creditScore(creditScore.getCurrentScore())
                        .eligibilityStatus("PENDING")
                        .build();

                CreditReport savedReport = reportRepository.save(report);
                reportsGenerated.increment();
                log.info("Report generated successfully for customer: {}", requestDTO.getCustomerId());

                return mapToResponseDTO(savedReport);
            } catch (Exception e) {
                reportErrors.increment();
                log.error("Error generating report for customer {}: {}", requestDTO.getCustomerId(), e.getMessage());
                throw new ReportGenerationException("Failed to generate report: " + e.getMessage());
            }
        });
    }

    public ReportResponseDTO getReport(Long reportId) {
        log.info("Fetching report: {}", reportId);

        CreditReport report = reportRepository.findById(reportId)
                .orElseThrow(() -> new ReportGenerationException("Report not found: " + reportId));

        return mapToResponseDTO(report);
    }

    private String buildReportContent(CustomerResponseDTO customer, CreditScoreResponseDTO creditScore) {
        StringBuilder content = new StringBuilder();
        content.append("=== CREDIT BUREAU REPORT ===\n");
        content.append("Report Generated: ").append(LocalDateTime.now().format(DateTimeFormatter.ISO_DATE_TIME)).append("\n\n");

        content.append("CUSTOMER INFORMATION\n");
        content.append("-------------------\n");
        content.append("Name: ").append(customer.getFirstName()).append(" ").append(customer.getLastName()).append("\n");
        content.append("Email: ").append(customer.getEmail()).append("\n");
        content.append("Status: ").append(customer.getStatus()).append("\n\n");

        content.append("CREDIT SCORE INFORMATION\n");
        content.append("------------------------\n");
        content.append("Current Score: ").append(creditScore.getCurrentScore()).append("/900\n");
        content.append("Category: ").append(creditScore.getCategory()).append("\n");
        content.append("Active Loans: ").append(creditScore.getTotalLoansActive()).append("\n");
        content.append("Outstanding Debt: ").append(creditScore.getTotalOutstandingDebt()).append("\n\n");

        content.append("ASSESSMENT\n");
        content.append("----------\n");
        content.append("This report indicates the creditworthiness of the applicant based on available data.\n");
        content.append("The credit score is calculated using multiple factors including payment history,\n");
        content.append("debt levels, and account management.\n");

        return content.toString();
    }

    private ReportResponseDTO mapToResponseDTO(CreditReport report) {
        return ReportResponseDTO.builder()
                .id(report.getId())
                .customerId(report.getCustomerId())
                .reportContent(report.getReportContent())
                .creditScore(report.getCreditScore())
                .eligibilityStatus(report.getEligibilityStatus())
                .generatedDate(report.getGeneratedDate())
                .lastUpdated(report.getLastUpdated())
                .build();
    }
}
