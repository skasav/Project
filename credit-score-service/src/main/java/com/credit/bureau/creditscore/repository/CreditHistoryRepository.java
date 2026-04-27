package com.credit.bureau.creditscore.repository;

import com.credit.bureau.creditscore.entity.CreditHistory;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface CreditHistoryRepository extends JpaRepository<CreditHistory, Long> {
    List<CreditHistory> findByCustomerIdOrderByRecordDateDesc(Long customerId);
}

