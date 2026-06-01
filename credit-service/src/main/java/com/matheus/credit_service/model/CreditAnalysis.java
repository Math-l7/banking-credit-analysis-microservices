package com.matheus.credit_service.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import com.matheus.credit_service.enums.AnalysisStatus;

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
public class CreditAnalysis {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false)
    private UUID customerId;

    @Column(nullable = false)
    private BigDecimal requestedAmount;
    @Column(nullable = false)
    private BigDecimal approvedAmount;

    @Column(nullable = false)
    private String cause;

    @Enumerated(EnumType.STRING)
    private AnalysisStatus analysisStatus = AnalysisStatus.PENDING;

    private LocalDateTime createdAt = LocalDateTime.now();

    public CreditAnalysis(UUID customerId, BigDecimal requestedAmount, BigDecimal approvedAmount,
            AnalysisStatus analysisStatus,
            LocalDateTime createdAt, String cause) {
        this.customerId = customerId;
        this.requestedAmount = requestedAmount;
        this.approvedAmount = approvedAmount;
        this.analysisStatus = analysisStatus;
        this.createdAt = createdAt;
        this.cause = cause;
    }

}
