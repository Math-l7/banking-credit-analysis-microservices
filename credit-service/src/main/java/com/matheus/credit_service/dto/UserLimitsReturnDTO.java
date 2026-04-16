package com.matheus.credit_service.dto;

import java.math.BigDecimal;
import java.util.UUID;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class UserLimitsReturnDTO {
    private UUID customerId;
    private BigDecimal totalLimit;
    private BigDecimal availableLimit;
    private BigDecimal usedLimit;
}
