package com.matheus.credit_service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import com.matheus.credit_service.client.CustomerClient;
import com.matheus.credit_service.client.CustomerReturnDTO;
import com.matheus.credit_service.client.CustomerStatus;
import com.matheus.credit_service.dto.CreditAnalysisInputDTO;
import com.matheus.credit_service.dto.CreditAnalysisReturnDTO;
import com.matheus.credit_service.dto.FraudResultEventDTO;
import com.matheus.credit_service.enums.AnalysisStatus;
import com.matheus.credit_service.exceptions.BusinessException;
import com.matheus.credit_service.exceptions.ConflictException;
import com.matheus.credit_service.exceptions.ResourceNotFoundException;
import com.matheus.credit_service.model.CreditAnalysis;
import com.matheus.credit_service.repository.CreditAnalysisRepository;
import com.matheus.credit_service.service.CreditAnalysisService;
import com.matheus.credit_service.service.UserLimitsService;

@ExtendWith(MockitoExtension.class)
public class CreditAnalysisServiceTest {

    @Mock
    private CreditAnalysisRepository creditAnalysisRepository;

    @Mock
    private UserLimitsService userLimitsService;

    @Mock
    private CustomerClient customerClient;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private CreditAnalysisService creditAnalysisService;

    private UUID customerId;
    private UUID creditAnalysisId;
    private CreditAnalysis creditAnalysis;
    private CustomerReturnDTO customerReturnDTO;
    private CreditAnalysisInputDTO creditAnalysisInputDTO;
    private FraudResultEventDTO fraudResultEventDTO;

    @BeforeEach
    void setUp() {
        customerId = UUID.fromString("b2c3d4e5-f6a7-8b9c-0d1e-2f3a4b5c6d7e");
        creditAnalysisId = UUID.fromString("9a8b7c6d-5e4f-3a2b-1c0d-e4f3a2b1c0d9");

        creditAnalysis = new CreditAnalysis(
                customerId,
                new BigDecimal("1500.00"),
                BigDecimal.ZERO,
                AnalysisStatus.PENDING,
                LocalDateTime.now(),
                "Análise enviada para validação.");
        creditAnalysis.setId(creditAnalysisId);

        customerReturnDTO = new CustomerReturnDTO();
        customerReturnDTO.setName("Matheus Silva");
        customerReturnDTO.setEmail("matheus@email.com");
        customerReturnDTO.setSalary(new BigDecimal("5000.00"));
        customerReturnDTO.setStatus(CustomerStatus.ACTIVE);

        creditAnalysisInputDTO = new CreditAnalysisInputDTO(
                new BigDecimal("1500.00"));

        fraudResultEventDTO = new FraudResultEventDTO(creditAnalysisId, AnalysisStatus.PENDING,
                "Sem indícios de fraude externa.");
    }


    @Test
    public void requestAnalysisTest_Success() {
        when(creditAnalysisRepository.existsByCustomerIdAndCreatedAtAfter(eq(customerId), any(LocalDateTime.class)))
                .thenReturn(false);
        when(customerClient.getCustomerById(customerId)).thenReturn(customerReturnDTO);

        CreditAnalysisReturnDTO result = creditAnalysisService.requestAnalysis(creditAnalysisInputDTO, customerId);

        assertEquals(result.getAnalysisStatus(), AnalysisStatus.PENDING);
        assertEquals(result.getCause(), "Análise enviada para validação.");

        verify(creditAnalysisRepository).save(any());
    }

    @Test
    public void requestAnalysisTest_WhenHasRecentRequest() {
        when(creditAnalysisRepository.existsByCustomerIdAndCreatedAtAfter(eq(customerId), any(LocalDateTime.class)))
                .thenReturn(true);

        assertThrows(ConflictException.class,
                () -> creditAnalysisService.requestAnalysis(creditAnalysisInputDTO, customerId));
    }

    @Test
    public void requestAnalysisTest_WhenClientIsBlocked() {
        when(creditAnalysisRepository.existsByCustomerIdAndCreatedAtAfter(eq(customerId), any(LocalDateTime.class)))
                .thenReturn(false);
        customerReturnDTO.setStatus(CustomerStatus.BLOCKED);
        when(customerClient.getCustomerById(customerId)).thenReturn(customerReturnDTO);

        assertThrows(BusinessException.class, () -> creditAnalysisService.requestAnalysis(creditAnalysisInputDTO, customerId));
    }


    @Test
    public void fraudResultTest_WhenIdIsInvalid() {
        when(creditAnalysisRepository.findById(creditAnalysisId)).thenReturn(Optional.empty());

        assertThrows(ConflictException.class, () -> creditAnalysisService.fraudResult(fraudResultEventDTO));
    }

    @Test
    public void fraudResultTest_SuccessWhenRejectedByExternalFraud() {
        fraudResultEventDTO.setStatus(AnalysisStatus.REJECTED);
        fraudResultEventDTO.setCause("Fraude detectada externamente.");

        when(creditAnalysisRepository.findById(creditAnalysisId)).thenReturn(Optional.of(creditAnalysis));
        when(customerClient.getCustomerById(customerId)).thenReturn(customerReturnDTO);

        creditAnalysisService.fraudResult(fraudResultEventDTO);

        assertEquals(creditAnalysis.getAnalysisStatus(), AnalysisStatus.REJECTED);
        assertEquals(creditAnalysis.getCause(), "Fraude detectada externamente.");
        verify(creditAnalysisRepository).save(creditAnalysis);
        verify(userLimitsService).getOrCreateLimit(any());
    }

    @Test
    public void fraudResultTest_SuccessApprovedBySalaryMargin() {
        fraudResultEventDTO.setStatus(AnalysisStatus.APPROVED); 

        when(creditAnalysisRepository.findById(creditAnalysisId)).thenReturn(Optional.of(creditAnalysis));
        when(customerClient.getCustomerById(customerId)).thenReturn(customerReturnDTO);

        creditAnalysisService.fraudResult(fraudResultEventDTO);

        assertEquals(creditAnalysis.getAnalysisStatus(), AnalysisStatus.APPROVED);
        assertEquals(creditAnalysis.getCause(), "Aprovado: Perfil seguro e dentro da margem salarial.");
        verify(creditAnalysisRepository).save(creditAnalysis);
        verify(userLimitsService).getOrCreateLimit(any());
    }

    @Test
    public void fraudResultTest_SuccessRejectedBySalaryMargin() {
        creditAnalysis.setRequestedAmount(new BigDecimal("2000.00"));
        fraudResultEventDTO.setStatus(AnalysisStatus.APPROVED);

        when(creditAnalysisRepository.findById(creditAnalysisId)).thenReturn(Optional.of(creditAnalysis));
        when(customerClient.getCustomerById(customerId)).thenReturn(customerReturnDTO);

        creditAnalysisService.fraudResult(fraudResultEventDTO);

        assertEquals(creditAnalysis.getAnalysisStatus(), AnalysisStatus.REJECTED);
        assertEquals(creditAnalysis.getCause(), "Rejeitado: Valor solicitado excede 30% do salário.");
        verify(creditAnalysisRepository).save(creditAnalysis);
        verify(userLimitsService).getOrCreateLimit(any());
    }


    @Test
    public void findByCustomerIdTest_Success() {
        when(creditAnalysisRepository.findAllByCustomerIdOrderByCreatedAtDesc(customerId))
                .thenReturn(List.of(creditAnalysis));

        List<CreditAnalysisReturnDTO> result = creditAnalysisService.findByCustomerId(customerId);

        assertFalse(result.isEmpty());
    }

    @Test
    public void findByStatusAndCustomerIdTest_Success() {
        when(creditAnalysisRepository.findByCustomerIdAndStatus(customerId, AnalysisStatus.PENDING))
                .thenReturn(List.of(creditAnalysis));

        List<CreditAnalysisReturnDTO> result = creditAnalysisService.findByStatusAndCustomerId(customerId, AnalysisStatus.PENDING);

        assertFalse(result.isEmpty());
    }

    @Test
    public void findByIdTest_Success() {
        when(creditAnalysisRepository.findById(creditAnalysisId)).thenReturn(Optional.of(creditAnalysis));

        CreditAnalysisReturnDTO result = creditAnalysisService.findById(creditAnalysisId);

        assertEquals(result.getCustomerId(), customerId);
    }

    @Test
    public void findByIdTest_WhenNotFound() {
        when(creditAnalysisRepository.findById(creditAnalysisId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> creditAnalysisService.findById(creditAnalysisId));
    }
}