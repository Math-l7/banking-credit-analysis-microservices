package com.matheus.credit_service.config;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.matheus.credit_service.dto.FraudResultEventDTO;
import com.matheus.credit_service.service.CreditAnalysisService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class FraudResultListener {

    private final CreditAnalysisService creditAnalysisService;

    @RabbitListener(queues = "fraud.result.queue")
    public void onFraudResult(FraudResultEventDTO event) {
        creditAnalysisService.fraudResult(event);
    }
}