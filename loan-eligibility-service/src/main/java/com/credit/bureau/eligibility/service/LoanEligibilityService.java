package com.credit.bureau.eligibility.service;

import com.credit.bureau.commons.exception.EligibilityCheckException;
import com.credit.bureau.eligibility.client.CreditScoreClient;
import com.credit.bureau.eligibility.dto.EligibilityCheckRequestDTO;
import com.credit.bureau.eligibility.dto.EligibilityResponseDTO;
import com.credit.bureau.eligibility.entity.LoanEligibility;
import com.credit.bureau.eligibility.repository.LoanEligibilityRepository;
import io.micrometer.core.instrument.Counter;
import io.micrometer.core.instrument.MeterRegistry;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@Transactional
public class LoanEligibilityService {

    @Autowired
    private LoanEligibilityRepository eligibilityRepository;

    @Autowired
    private CreditScoreClient creditScoreClient;

    private final Counter eligibilityApproved;
    private final Counter eligibilityRejected;
    private final Counter eligibilityUnderReview;
    private final Counter eligibilityErrors;

    public LoanEligibilityService(MeterRegistry registry) {
        this.eligibilityApproved = Counter.builder("loan_eligibility_decisions_total")
                .tag("decision", "approved")
                .description("Total approved loan eligibility decisions")
                .register(registry);
        this.eligibilityRejected = Counter.builder("loan_eligibility_decisions_total")
                .tag("decision", "rejected")
                .description("Total rejected loan eligibility decisions")
                .register(registry);
        this.eligibilityUnderReview = Counter.builder("loan_eligibility_decisions_total")
                .tag("decision", "under_review")
                .description("Total under-review loan eligibility decisions")
                .register(registry);
        this.eligibilityErrors = Counter.builder("loan_eligibility_errors_total")
                .description("Total loan eligibility check errors")
                .register(registry);
    }

    public EligibilityResponseDTO checkEligibility(EligibilityCheckRequestDTO requestDTO) {
        log.info("Checking eligibility for customer: {}", requestDTO.getCustomerId());

        try {
            var creditScore = creditScoreClient.getCreditScore(requestDTO.getCustomerId());
            log.info("Retrieved credit score: {} for customer: {}",
                    creditScore.getCurrentScore(), requestDTO.getCustomerId());

            LoanEligibility.EligibilityStatus status;
            String decision;
            String reason;
            Double recommendedAmount;
            Double recommendedRate;

            int score = creditScore.getCurrentScore();

            if (score >= 750) {
                status = LoanEligibility.EligibilityStatus.APPROVED;
                decision = "Approved";
                reason = "Excellent credit score and financial profile";
                recommendedAmount = requestDTO.getLoanAmount() * 1.2;
                recommendedRate = 7.5;
                eligibilityApproved.increment();
            } else if (score >= 670) {
                if (requestDTO.getLoanAmount() <= 500000) {
                    status = LoanEligibility.EligibilityStatus.APPROVED;
                    decision = "Approved";
                    reason = "Good credit score, approved for requested amount";
                    recommendedAmount = requestDTO.getLoanAmount();
                    recommendedRate = 9.5;
                    eligibilityApproved.increment();
                } else {
                    status = LoanEligibility.EligibilityStatus.UNDER_REVIEW;
                    decision = "Under Review";
                    reason = "Good score but requested amount is high, needs manual review";
                    recommendedAmount = 500000.0;
                    recommendedRate = 10.0;
                    eligibilityUnderReview.increment();
                }
            } else if (score >= 580) {
                status = LoanEligibility.EligibilityStatus.UNDER_REVIEW;
                decision = "Under Review";
                reason = "Fair credit score, requires additional documentation";
                recommendedAmount = requestDTO.getLoanAmount() * 0.8;
                recommendedRate = 12.5;
                eligibilityUnderReview.increment();
            } else {
                status = LoanEligibility.EligibilityStatus.REJECTED;
                decision = "Rejected";
                reason = "Credit score is below minimum threshold for approval";
                recommendedAmount = 0.0;
                recommendedRate = 0.0;
                eligibilityRejected.increment();
            }

            LoanEligibility eligibility = LoanEligibility.builder()
                    .customerId(requestDTO.getCustomerId())
                    .status(status)
                    .decision(decision)
                    .reason(reason)
                    .recommendedLoanAmount(recommendedAmount)
                    .recommendedInterestRate(recommendedRate)
                    .build();

            LoanEligibility saved = eligibilityRepository.save(eligibility);
            log.info("Eligibility check completed for customer: {} with status: {}",
                    requestDTO.getCustomerId(), status);

            return mapToResponseDTO(saved);
        } catch (Exception e) {
            eligibilityErrors.increment();
            log.error("Error checking eligibility for customer {}: {}",
                    requestDTO.getCustomerId(), e.getMessage());
            throw new EligibilityCheckException("Failed to check eligibility: " + e.getMessage());
        }
    }

    public EligibilityResponseDTO getEligibility(Long customerId) {
        log.info("Fetching eligibility for customer: {}", customerId);

        LoanEligibility eligibility = eligibilityRepository.findLatestByCustomerId(customerId)
                .orElseThrow(() -> new EligibilityCheckException("No eligibility record found for customer: " + customerId));

        return mapToResponseDTO(eligibility);
    }

    private EligibilityResponseDTO mapToResponseDTO(LoanEligibility eligibility) {
        return EligibilityResponseDTO.builder()
                .id(eligibility.getId())
                .customerId(eligibility.getCustomerId())
                .status(eligibility.getStatus().toString())
                .decision(eligibility.getDecision())
                .reason(eligibility.getReason())
                .recommendedLoanAmount(eligibility.getRecommendedLoanAmount())
                .recommendedInterestRate(eligibility.getRecommendedInterestRate())
                .evaluationDate(eligibility.getEvaluationDate())
                .lastUpdated(eligibility.getLastUpdated())
                .build();
    }
}
