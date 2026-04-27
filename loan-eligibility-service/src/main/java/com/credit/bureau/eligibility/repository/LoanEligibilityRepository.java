package com.credit.bureau.eligibility.repository;

import com.credit.bureau.eligibility.entity.LoanEligibility;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface LoanEligibilityRepository extends JpaRepository<LoanEligibility, Long> {
    @Query("SELECT l FROM LoanEligibility l WHERE l.customerId = :customerId ORDER BY l.evaluationDate DESC LIMIT 1")
    Optional<LoanEligibility> findLatestByCustomerId(@Param("customerId") Long customerId);
}

