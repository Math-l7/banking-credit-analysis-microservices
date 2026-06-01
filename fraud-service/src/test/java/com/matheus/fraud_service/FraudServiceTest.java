package com.matheus.fraud_service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.amqp.rabbit.core.RabbitTemplate;

import com.matheus.fraud_service.dto.CreditProposalEventDTO;
import com.matheus.fraud_service.dto.FraudResultEventDTO;
import com.matheus.fraud_service.enums.AnalysisStatus;
import com.matheus.fraud_service.exceptions.BusinessException;
import com.matheus.fraud_service.repository.FraudAnalysisRepository;
import com.matheus.fraud_service.service.FraudService;

@ExtendWith(MockitoExtension.class)
public class FraudServiceTest {

    @Mock
    private FraudAnalysisRepository fraudAnalysisRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @InjectMocks
    private FraudService fraudService;

    private UUID proposalId;
    private UUID customerId;
    private CreditProposalEventDTO creditProposalEventDTO;

    @BeforeEach
    void setUp() {
        proposalId = UUID.fromString("00000000-0000-0000-0000-000000000001");
        customerId = UUID.fromString("00000000-0000-0000-0000-000000000002");

        creditProposalEventDTO = new CreditProposalEventDTO();
        creditProposalEventDTO.setProposalId(proposalId);
        creditProposalEventDTO.setCustomerId(customerId);
        creditProposalEventDTO.setRequestedAmount(new BigDecimal("500.00"));
        creditProposalEventDTO.setCustomerSalary(new BigDecimal("10000.00"));
    }

    @Test
    public void fraudAnalysisTest_SuccessApproved() {
        when(fraudAnalysisRepository.existsByProposalId(proposalId)).thenReturn(false);
        when(fraudAnalysisRepository.countByCustomerIdAndStatusAndAnalyzedAtAfter(eq(customerId), eq(AnalysisStatus.REJECTED), any(LocalDateTime.class)))
                .thenReturn(0);

        FraudResultEventDTO result = fraudService.fraudAnalysis(creditProposalEventDTO);

        assertEquals(AnalysisStatus.APPROVED, result.getStatus());
        assertEquals("Perfil aprovado.", result.getCause());
        
        verify(fraudAnalysisRepository).save(any());
        verify(rabbitTemplate).convertAndSend(eq("fraud.result.exchange"), eq("fraud.result.rk"), any(FraudResultEventDTO.class));
    }

    @Test
    public void fraudAnalysisTest_WhenAlreadyExistsProposalId() {
        when(fraudAnalysisRepository.existsByProposalId(proposalId)).thenReturn(true);

        assertThrows(BusinessException.class, () -> fraudService.fraudAnalysis(creditProposalEventDTO));
    }

    @Test
    public void fraudAnalysisTest_SuccessRejected() {
        when(fraudAnalysisRepository.existsByProposalId(proposalId)).thenReturn(false);
        when(fraudAnalysisRepository.countByCustomerIdAndStatusAndAnalyzedAtAfter(eq(customerId), eq(AnalysisStatus.REJECTED), any(LocalDateTime.class)))
                .thenReturn(3);

        FraudResultEventDTO result = fraudService.fraudAnalysis(creditProposalEventDTO);

        assertEquals(AnalysisStatus.REJECTED, result.getStatus());
        assertEquals("Risco de fraude devido comportamento suspeito.", result.getCause());
        
        verify(fraudAnalysisRepository).save(any());
    }
}