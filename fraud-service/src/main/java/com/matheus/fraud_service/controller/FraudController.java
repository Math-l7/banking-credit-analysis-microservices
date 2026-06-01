package com.matheus.fraud_service.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.matheus.fraud_service.dto.CreditProposalEventDTO;
import com.matheus.fraud_service.service.FraudService;

import lombok.RequiredArgsConstructor;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

@RestController
@RequestMapping("/fraud")
@RequiredArgsConstructor
public class FraudController {

    private final FraudService fraudService;

    @PostMapping
    @ResponseStatus(HttpStatus.OK)
    public void fraudAnalysis(@RequestBody CreditProposalEventDTO input) {
        fraudService.fraudAnalysis(input);
    }

}
