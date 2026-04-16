package com.matheus.credit_service.dto.notification;

import java.math.BigDecimal;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;


@Getter
@Setter
@AllArgsConstructor
public class NotificationConsumedDTO {
    private String email;
    private BigDecimal amount;
}
