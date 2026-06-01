package com.matheus.notification_service.dto;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class SendAnalysisReceivedDTO {
    private String email;
    private BigDecimal amount;
}
