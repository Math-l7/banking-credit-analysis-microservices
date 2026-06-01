package com.matheus.credit_service.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.matheus.credit_service.dto.PaymentRequestDTO;
import com.matheus.credit_service.dto.TransactionRequestDTO;
import com.matheus.credit_service.dto.UserLimitsInputDTO;
import com.matheus.credit_service.dto.UserLimitsReturnDTO;
import com.matheus.credit_service.service.UserLimitsService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.UUID;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;


@RestController
@RequestMapping("/user-limits")
@RequiredArgsConstructor
public class UserLimitsController {

    private final UserLimitsService userLimitsService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @PreAuthorize("hasRole('ADMIN')")
    public UserLimitsReturnDTO getOrCreateLimit(@RequestBody @Valid UserLimitsInputDTO input) {
        return userLimitsService.getOrCreateLimit(input);
    }

    @PutMapping("/consume")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('ADMIN')")
    public UserLimitsReturnDTO consumeLimit(@RequestBody @Valid TransactionRequestDTO input) {
        return userLimitsService.consumeLimit(input);
    }

    @PutMapping("/release")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('ADMIN')")
    public UserLimitsReturnDTO releaseUsedLimit(@RequestBody @Valid PaymentRequestDTO input) {
        return userLimitsService.releaseUsedLimit(input);
    }

    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasRole('ADMIN')")
    public UserLimitsReturnDTO findByCustomerId(@PathVariable UUID id) {
        return userLimitsService.findByCustomerId(id);
    }

    @GetMapping("/me")
    @ResponseStatus(HttpStatus.OK)
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')") 
    public UserLimitsReturnDTO getMyLimit(@AuthenticationPrincipal Jwt jwt) {
        UUID customerId = UUID.fromString(jwt.getSubject());
        return userLimitsService.findByCustomerId(customerId);
    }

    

}
