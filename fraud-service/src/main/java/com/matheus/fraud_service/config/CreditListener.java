package com.matheus.fraud_service.config;

import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import com.matheus.fraud_service.dto.CreditProposalEventDTO;
import com.matheus.fraud_service.service.FraudService;

import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class CreditListener {

    private final FraudService fraudService;

    @RabbitListener(queues = "credit.queue")
    public void execute(CreditProposalEventDTO input) {
        fraudService.fraudAnalysis(input);
    }

}
