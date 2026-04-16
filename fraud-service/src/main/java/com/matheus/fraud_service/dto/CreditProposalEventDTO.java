package com.matheus.fraud_service.dto;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@NoArgsConstructor
public class CreditProposalEventDTO {
    private UUID proposalId;
    private UUID customerId;
    private BigDecimal requestedAmount;
    private BigDecimal customerSalary;
}
