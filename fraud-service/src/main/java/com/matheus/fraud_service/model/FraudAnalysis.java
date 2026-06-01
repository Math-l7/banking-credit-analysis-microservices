package com.matheus.fraud_service.model;

import java.time.LocalDateTime;
import java.util.UUID;

import com.matheus.fraud_service.enums.AnalysisStatus;
import com.matheus.fraud_service.enums.RiskLevel;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class FraudAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private UUID id;

    @Column(nullable = false)
    private UUID proposalId;

    @Column(nullable = false)
    private UUID customerId;

    private Integer riskScore;

    @Enumerated(EnumType.STRING)
    private RiskLevel riskLevel;

    @Enumerated(EnumType.STRING)
    private AnalysisStatus status;

    private String cause;

    private LocalDateTime analyzedAt = LocalDateTime.now();

    public FraudAnalysis(UUID proposalId, UUID customerId, Integer riskScore, RiskLevel riskLevel,
            AnalysisStatus status, String cause, LocalDateTime analyzedAt) {
                this.proposalId = proposalId;
                this.customerId = customerId;
                this.riskScore = riskScore;
                this.riskLevel = riskLevel;
                this.status = status;
                this.cause = cause;
                this.analyzedAt = analyzedAt;
    }

}
