package com.matheus.credit_service.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.matheus.credit_service.client.CustomerClient;
import com.matheus.credit_service.client.CustomerReturnDTO;
import com.matheus.credit_service.client.CustomerStatus;
import com.matheus.credit_service.dto.CreditAnalysisInputDTO;
import com.matheus.credit_service.dto.CreditAnalysisReturnDTO;
import com.matheus.credit_service.dto.CreditProposalEventDTO;
import com.matheus.credit_service.dto.FraudResultEventDTO;
import com.matheus.credit_service.dto.UserLimitsInputDTO;
import com.matheus.credit_service.dto.notification.NotificationReceivedDTO;
import com.matheus.credit_service.dto.notification.NotificationResultDTO;
import com.matheus.credit_service.enums.AnalysisStatus;
import com.matheus.credit_service.exceptions.BusinessException;
import com.matheus.credit_service.exceptions.ConflictException;
import com.matheus.credit_service.exceptions.ResourceNotFoundException;
import com.matheus.credit_service.model.CreditAnalysis;
import com.matheus.credit_service.repository.CreditAnalysisRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CreditAnalysisService {

    private final CreditAnalysisRepository creditAnalysisRepository;
    private final UserLimitsService userLimitsService;
    private final CustomerClient customerClient;
    private final RabbitTemplate rabbitTemplate;

    private CreditAnalysisReturnDTO toDto(CreditAnalysis creditAnalysis) {
        return new CreditAnalysisReturnDTO(creditAnalysis.getCustomerId(), creditAnalysis.getAnalysisStatus(),
                creditAnalysis.getApprovedAmount(), creditAnalysis.getCause());
    }

    @Transactional
    public CreditAnalysisReturnDTO requestAnalysis(CreditAnalysisInputDTO input, UUID customerId) {
        boolean isRecent = creditAnalysisRepository.existsByCustomerIdAndCreatedAtAfter(customerId,
                LocalDateTime.now().minusDays(15));

        if (isRecent) {
            throw new ConflictException("Você já possui uma análise recente.");
        }

        CustomerReturnDTO customerCLientDto = customerClient.getCustomerById(customerId);
        if (customerCLientDto.getStatus().equals(CustomerStatus.BLOCKED)) {
            throw new BusinessException("Análise negada: O cliente está com o status BLOQUEADO.");
        }

        CreditAnalysis creditAnalysis = new CreditAnalysis(customerId, input.getRequestedAmount(),
                BigDecimal.ZERO,
                AnalysisStatus.PENDING, LocalDateTime.now(), "Análise enviada para validação.");

        creditAnalysisRepository.save(creditAnalysis);

        CreditProposalEventDTO event = new CreditProposalEventDTO(
                creditAnalysis.getId(),
                customerId,
                input.getRequestedAmount(),
                customerCLientDto.getSalary());

        rabbitTemplate.convertAndSend("credit.analysis", "credit.routingKey", event);

        rabbitTemplate.convertAndSend("notification.exchange", "notification.received.rk",
                new NotificationReceivedDTO(customerCLientDto.getEmail(), input.getRequestedAmount()));
        return toDto(creditAnalysis);

    }

    public void fraudResult(FraudResultEventDTO input) {
        CreditAnalysis creditAnalysis = creditAnalysisRepository.findById(input.getProposalId())
                .orElseThrow(() -> new ConflictException("ID inválido"));
        CustomerReturnDTO customer = customerClient.getCustomerById(creditAnalysis.getCustomerId());

        if (input.getStatus().equals(AnalysisStatus.REJECTED)) {
            creditAnalysis.setAnalysisStatus(input.getStatus());
            creditAnalysis.setCause(input.getCause());
        } else {
            BigDecimal limitMargin = customer.getSalary().multiply(new BigDecimal("0.3"));

            if (creditAnalysis.getRequestedAmount().compareTo(limitMargin) <= 0) {
                creditAnalysis.setAnalysisStatus(AnalysisStatus.APPROVED);
                creditAnalysis.setCause("Aprovado: Perfil seguro e dentro da margem salarial.");
            } else {
                creditAnalysis.setAnalysisStatus(AnalysisStatus.REJECTED);
                creditAnalysis.setCause("Rejeitado: Valor solicitado excede 30% do salário.");
            }

        }

        userLimitsService.getOrCreateLimit(
                new UserLimitsInputDTO(creditAnalysis.getCustomerId(), creditAnalysis.getApprovedAmount()));
        creditAnalysisRepository.save(creditAnalysis);
        rabbitTemplate.convertAndSend("notification.exchange", "notification.finished.rk",
                new NotificationResultDTO(customer.getEmail(), creditAnalysis.getAnalysisStatus(),
                        creditAnalysis.getCause()));

    }

    public List<CreditAnalysisReturnDTO> findByCustomerId(UUID customerId) {
        List<CreditAnalysis> creditsAnalysis = creditAnalysisRepository
                .findAllByCustomerIdOrderByCreatedAtDesc(customerId);

        return creditsAnalysis.stream().map(c -> toDto(c)).toList();
    }

    public List<CreditAnalysisReturnDTO> findByStatusAndCustomerId(UUID customerId, AnalysisStatus status) {
        List<CreditAnalysis> creditsAnalysis = creditAnalysisRepository.findByCustomerIdAndStatus(customerId, status);
        return creditsAnalysis.stream().map(c -> toDto(c)).toList();
    }

    public CreditAnalysisReturnDTO findById(UUID id) {
        CreditAnalysis creditAnalysis = creditAnalysisRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ID inválido."));
        return toDto(creditAnalysis);
    }

}
