package com.matheus.fraud_service.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.matheus.fraud_service.dto.CreditProposalEventDTO;
import com.matheus.fraud_service.dto.FraudResultEventDTO;
import com.matheus.fraud_service.enums.AnalysisStatus;
import com.matheus.fraud_service.enums.RiskLevel;
import com.matheus.fraud_service.exceptions.BusinessException;
import com.matheus.fraud_service.model.FraudAnalysis;
import com.matheus.fraud_service.repository.FraudAnalysisRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class FraudService {

    private final FraudAnalysisRepository fraudAnalysisRepository;
    private final RabbitTemplate rabbitTemplate;

    private RiskLevel determineRiskLevel(Integer score) {
        if (score >= 70)
            return RiskLevel.HIGH;
        if (score >= 30)
            return RiskLevel.MEDIUM;
        return RiskLevel.LOW;
    }

    @Transactional
    public FraudResultEventDTO fraudAnalysis(CreditProposalEventDTO input) {
        if (fraudAnalysisRepository.existsByProposalId(input.getProposalId())) {
            throw new BusinessException("Requisição já registrada.");
        }

        Integer riskScore = 0;

        if (input.getCustomerSalary().compareTo(input.getRequestedAmount().multiply(new BigDecimal(10))) < 0) {
            riskScore += 40;
        }

        if (fraudAnalysisRepository.countByCustomerIdAndStatusAndAnalyzedAtAfter(input.getCustomerId(),
                AnalysisStatus.REJECTED, LocalDateTime.now().minusDays(1)) >= 3) {
            riskScore += 60;
        }

        AnalysisStatus status = (riskScore < 60) ? AnalysisStatus.APPROVED : AnalysisStatus.REJECTED;
        String cause = (status.equals(AnalysisStatus.REJECTED)) ? "Risco de fraude devido comportamento suspeito."
                : "Perfil aprovado.";

        RiskLevel riskLevel = determineRiskLevel(riskScore);

        FraudAnalysis fraud = new FraudAnalysis(input.getProposalId(), input.getCustomerId(), riskScore, riskLevel,
                status, cause, LocalDateTime.now());
        fraudAnalysisRepository.save(fraud);

        FraudResultEventDTO result = new FraudResultEventDTO(input.getProposalId(), status, cause);
        rabbitTemplate.convertAndSend("fraud.result.exchange", "fraud.result.rk", result);

        return result;

    }

}
