package com.matheus.credit_service.dto;

import java.util.UUID;

import com.matheus.credit_service.enums.AnalysisStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class FraudResultEventDTO {
    private UUID proposalId;
    private AnalysisStatus status;
    private String cause;
}
