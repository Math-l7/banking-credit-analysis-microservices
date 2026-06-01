package com.matheus.credit_service.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.matheus.credit_service.dto.CreditAnalysisInputDTO;
import com.matheus.credit_service.dto.CreditAnalysisReturnDTO;
import com.matheus.credit_service.enums.AnalysisStatus;
import com.matheus.credit_service.service.CreditAnalysisService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;
import java.util.UUID;

import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;

@RestController
@RequestMapping("/credit-analysis")
@RequiredArgsConstructor
public class CreditAnalysisController {

    private final CreditAnalysisService creditAnalysisService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('USER')")
    public CreditAnalysisReturnDTO requestAnalysis(@RequestBody @Valid CreditAnalysisInputDTO input,
            @AuthenticationPrincipal Jwt jwt) {
        UUID customerId = UUID.fromString(jwt.getSubject());
        return creditAnalysisService.requestAnalysis(input, customerId);
    }

    @GetMapping("/customer/{customerId}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('ADMIN')")
    public List<CreditAnalysisReturnDTO> findByCustomerId(@PathVariable UUID customerId) {
        return creditAnalysisService.findByCustomerId(customerId);
    }

    @GetMapping("/customer/{customerId}/status")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('ADMIN')")
    public List<CreditAnalysisReturnDTO> findByStatusAndCustomerId(@PathVariable UUID customerId,
            @RequestParam AnalysisStatus status) {
        return creditAnalysisService.findByStatusAndCustomerId(customerId, status);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('ADMIN')")
    public CreditAnalysisReturnDTO findById(@PathVariable UUID id) {
        return creditAnalysisService.findById(id);
    }

    @GetMapping("/my-history")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('USER')")
    public List<CreditAnalysisReturnDTO> getMyHistory(@AuthenticationPrincipal Jwt jwt) {
        UUID customerId = UUID.fromString(jwt.getSubject());
        return creditAnalysisService.findByCustomerId(customerId);
    }

}
