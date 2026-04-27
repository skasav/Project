package com.credit.bureau.report.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ReportResponseDTO {
    private Long id;
    private Long customerId;
    private String reportContent;
    private Integer creditScore;
    private String eligibilityStatus;
    private LocalDateTime generatedDate;
    private LocalDateTime lastUpdated;
}

