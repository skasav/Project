package com.credit.bureau.creditscore.service;

import com.credit.bureau.commons.exception.CreditScoreCalculationException;
import com.credit.bureau.commons.exception.CustomerNotFoundException;
import com.credit.bureau.creditscore.dto.CreditScoreRequestDTO;
import com.credit.bureau.creditscore.dto.CreditScoreResponseDTO;
import com.credit.bureau.creditscore.dto.ScoreHistoryDTO;
import com.credit.bureau.creditscore.entity.CreditHistory;
import com.credit.bureau.creditscore.entity.CreditProfile;
import com.credit.bureau.creditscore.repository.CreditHistoryRepository;
import com.credit.bureau.creditscore.repository.CreditProfileRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class CreditScoreService {

    @Autowired
    private CreditProfileRepository creditProfileRepository;

    @Autowired
    private CreditHistoryRepository creditHistoryRepository;

    public CreditScoreResponseDTO calculateCreditScore(CreditScoreRequestDTO requestDTO) {
        log.info("Calculating credit score for customer ID: {}", requestDTO.getCustomerId());

        try {
            CreditProfile profile = creditProfileRepository.findByCustomerId(requestDTO.getCustomerId())
                    .orElse(CreditProfile.builder()
                            .customerId(requestDTO.getCustomerId())
                            .build());

            Integer previousScore = profile.getCurrentScore();
            Integer newScore = calculateScoreBasedOnRules(requestDTO);

            CreditProfile.ScoreCategory category = determineCategory(newScore);

            profile.setCurrentScore(newScore);
            profile.setCategory(category);
            profile.setTotalLoansActive(requestDTO.getTotalLoansActive());
            profile.setTotalOutstandingDebt(requestDTO.getTotalOutstandingDebt());
            profile.setPaymentHistoryMonths(requestDTO.getPaymentHistoryMonths());
            profile.setDebtToIncomeRatio(requestDTO.getDebtToIncomeRatio());

            CreditProfile savedProfile = creditProfileRepository.save(profile);
            log.info("Credit score calculated: {}", newScore);

            // Record history
            String changeReason = previousScore != null ?
                    "Score updated from " + previousScore + " to " + newScore :
                    "Initial credit profile creation";

            CreditHistory history = CreditHistory.builder()
                    .customerId(requestDTO.getCustomerId())
                    .scoreAtTime(newScore)
                    .categoryAtTime(category)
                    .changeReason(changeReason)
                    .build();
            creditHistoryRepository.save(history);

            return mapToResponseDTO(savedProfile);
        } catch (Exception e) {
            log.error("Error calculating credit score for customer {}: {}", requestDTO.getCustomerId(), e.getMessage());
            throw new CreditScoreCalculationException("Failed to calculate credit score: " + e.getMessage());
        }
    }

    public CreditScoreResponseDTO getCreditScore(Long customerId) {
        log.info("Fetching credit score for customer ID: {}", customerId);

        CreditProfile profile = creditProfileRepository.findByCustomerId(customerId)
                .orElseThrow(() -> new CustomerNotFoundException("Credit profile not found for customer: " + customerId));

        return mapToResponseDTO(profile);
    }

    private Integer calculateScoreBasedOnRules(CreditScoreRequestDTO requestDTO) {
        int score = 300; // Base score

        // Payment history weight (35%)
        int paymentScore = Math.min(requestDTO.getPaymentHistoryMonths() / 12, 10) * 35;
        score += paymentScore / 10;

        // Credit utilization weight (30%) - lower debt-to-income ratio is better
        double debtRatio = requestDTO.getDebtToIncomeRatio();
        int debtScore = 0;
        if (debtRatio <= 0.1) debtScore = 300; // Excellent
        else if (debtRatio <= 0.3) debtScore = 250;
        else if (debtRatio <= 0.5) debtScore = 200;
        else if (debtRatio <= 0.7) debtScore = 150;
        else debtScore = 100;
        score += (debtScore * 30) / 100;

        // Loan diversity weight (15%)
        int loanScore = Math.min(requestDTO.getTotalLoansActive(), 10) * 15;
        score += (loanScore) / 10;

        // Account age weight (20%) - implicit through payment history already counted
        score += 50; // Base for account age assumption

        // Cap score at 900
        return Math.min(Math.max(score, 300), 900);
    }

    private CreditProfile.ScoreCategory determineCategory(Integer score) {
        if (score >= 750) return CreditProfile.ScoreCategory.EXCELLENT;
        else if (score >= 670) return CreditProfile.ScoreCategory.GOOD;
        else if (score >= 580) return CreditProfile.ScoreCategory.FAIR;
        else if (score >= 300) return CreditProfile.ScoreCategory.POOR;
        else return CreditProfile.ScoreCategory.NO_HISTORY;
    }

    private CreditScoreResponseDTO mapToResponseDTO(CreditProfile profile) {
        List<CreditHistory> histories = creditHistoryRepository.findByCustomerIdOrderByRecordDateDesc(profile.getCustomerId());
        List<ScoreHistoryDTO> historyDTOs = histories.stream()
                .limit(10)
                .map(h -> ScoreHistoryDTO.builder()
                        .id(h.getId())
                        .scoreAtTime(h.getScoreAtTime())
                        .categoryAtTime(h.getCategoryAtTime().toString())
                        .changeReason(h.getChangeReason())
                        .recordDate(h.getRecordDate())
                        .build())
                .collect(Collectors.toList());

        return CreditScoreResponseDTO.builder()
                .id(profile.getId())
                .customerId(profile.getCustomerId())
                .currentScore(profile.getCurrentScore())
                .category(profile.getCategory().toString())
                .totalLoansActive(profile.getTotalLoansActive())
                .totalOutstandingDebt(profile.getTotalOutstandingDebt())
                .paymentHistoryMonths(profile.getPaymentHistoryMonths())
                .debtToIncomeRatio(profile.getDebtToIncomeRatio())
                .profileCreatedDate(profile.getProfileCreatedDate())
                .lastScoreUpdateDate(profile.getLastScoreUpdateDate())
                .recentHistory(historyDTOs)
                .build();
    }
}

