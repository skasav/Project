package com.credit.bureau.creditscore.repository;

import com.credit.bureau.creditscore.entity.CreditProfile;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface CreditProfileRepository extends JpaRepository<CreditProfile, Long> {
    Optional<CreditProfile> findByCustomerId(Long customerId);
    List<CreditProfile> findByCategoryOrderByCurrentScoreDesc(CreditProfile.ScoreCategory category);
}

