package com.credit.bureau.report.repository;

import com.credit.bureau.report.entity.CreditReport;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.Optional;
import java.util.List;

@Repository
public interface CreditReportRepository extends JpaRepository<CreditReport, Long> {
    @Query("SELECT c FROM CreditReport c WHERE c.customerId = :customerId ORDER BY c.generatedDate DESC LIMIT 1")
    Optional<CreditReport> findLatestByCustomerId(@Param("customerId") Long customerId);

    List<CreditReport> findByCustomerIdOrderByGeneratedDateDesc(Long customerId);
}

