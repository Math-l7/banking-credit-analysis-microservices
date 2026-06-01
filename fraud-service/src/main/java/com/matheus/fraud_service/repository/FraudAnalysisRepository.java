package com.matheus.fraud_service.repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.matheus.fraud_service.enums.AnalysisStatus;
import com.matheus.fraud_service.model.FraudAnalysis;

public interface FraudAnalysisRepository extends JpaRepository<FraudAnalysis, UUID> {
    boolean existsByProposalId(UUID proposalId);

    Optional<FraudAnalysis> findByProposalId(UUID proposalId);

    List<FraudAnalysis> findAllByCustomerIdOrderByAnalyzedAtDesc(UUID customerId);

    Integer countByCustomerIdAndStatusAndAnalyzedAtAfter(UUID customerId, AnalysisStatus status, LocalDateTime date);
}
