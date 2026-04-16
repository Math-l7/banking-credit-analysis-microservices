package com.matheus.credit_service.dto;

import java.math.BigDecimal;
import java.util.UUID;

import com.matheus.credit_service.enums.AnalysisStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CreditAnalysisReturnDTO {
    private UUID customerId;
    private AnalysisStatus analysisStatus;
    private BigDecimal amountApproved;
    private String cause;
}
