package com.matheus.credit_service.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.matheus.credit_service.enums.AnalysisStatus;
import com.matheus.credit_service.model.CreditAnalysis;

public interface CreditAnalysisRepository extends JpaRepository<CreditAnalysis, UUID> {

   List<CreditAnalysis> findAllByCustomerIdOrderByCreatedAtDesc(UUID customerId);

    List<CreditAnalysis> findByCustomerIdAndStatus(UUID customerId, AnalysisStatus status);

    boolean existsByCustomerIdAndCreatedAtAfter(UUID customerId, LocalDateTime time);
    
}
