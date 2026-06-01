package com.matheus.credit_service.service;

import java.math.BigDecimal;
import java.util.Optional;
import java.util.UUID;

import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;

import com.matheus.credit_service.client.CustomerClient;
import com.matheus.credit_service.client.CustomerReturnDTO;
import com.matheus.credit_service.dto.PaymentRequestDTO;
import com.matheus.credit_service.dto.TransactionRequestDTO;
import com.matheus.credit_service.dto.UserLimitsInputDTO;
import com.matheus.credit_service.dto.UserLimitsReturnDTO;
import com.matheus.credit_service.dto.notification.NotificationConsumedDTO;
import com.matheus.credit_service.dto.notification.NotificationReleasedDTO;
import com.matheus.credit_service.exceptions.BusinessException;
import com.matheus.credit_service.exceptions.ResourceNotFoundException;
import com.matheus.credit_service.model.UserLimits;
import com.matheus.credit_service.repository.UserLimitsRepository;

import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class UserLimitsService {

    private final UserLimitsRepository userLimitsRepository;
    private final RabbitTemplate rabbitTemplate;
    private final CustomerClient customerClient;

    private UserLimitsReturnDTO toDto(UserLimits input) {
        return new UserLimitsReturnDTO(input.getCustomerId(), input.getTotalLimit(),
                input.getTotalLimit().subtract(input.getUsedLimit()), input.getUsedLimit());
    }

    @Transactional
    public UserLimitsReturnDTO getOrCreateLimit(UserLimitsInputDTO input) {
        Optional<UserLimits> userLimits = userLimitsRepository.findByCustomerId(input.getCustomerId());

        UserLimits newUserLimits;

        if (userLimits.isEmpty()) {
            newUserLimits = new UserLimits(input.getCustomerId(), input.getAmount(), BigDecimal.ZERO);
        } else {
            newUserLimits = userLimits.get();
            newUserLimits.setTotalLimit(newUserLimits.getTotalLimit().add(input.getAmount()));
        }

        userLimitsRepository.save(newUserLimits);
        return toDto(newUserLimits);
    }

    public UserLimitsReturnDTO findByCustomerId(UUID customerId) {
        UserLimits userLimits = userLimitsRepository.findByCustomerId(customerId)
                .orElseThrow(
                        () -> new ResourceNotFoundException("Limite não encontrado para o cliente: " + customerId));

        return toDto(userLimits);
    }

    @Transactional
    public UserLimitsReturnDTO consumeLimit(TransactionRequestDTO input) {
        CustomerReturnDTO customer = customerClient.getCustomerById(input.getCustomerId());
        UserLimits userLimits = userLimitsRepository.findByCustomerId(input.getCustomerId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Impossível consumir limite: Cliente não possui registro de crédito."));

        BigDecimal totalAmount = input.getTransactionAmount().add(userLimits.getUsedLimit());

        if (userLimits.getTotalLimit().compareTo(totalAmount) < 0) {
            throw new BusinessException("Transação negada: Limite insuficiente para realizar esta operação.");
        }

        userLimits.setUsedLimit(userLimits.getUsedLimit().add(input.getTransactionAmount()));
        userLimitsRepository.save(userLimits);

        rabbitTemplate.convertAndSend("notification.exchange", "notification.consumed.rk",
                new NotificationConsumedDTO(customer.getEmail(), input.getTransactionAmount()));
        return toDto(userLimits);
    }

    @Transactional
    public UserLimitsReturnDTO releaseUsedLimit(PaymentRequestDTO input) {
        CustomerReturnDTO customer = customerClient.getCustomerById(input.getCustomerId()); 
        UserLimits userLimits = userLimitsRepository.findByCustomerId(input.getCustomerId())
                .orElseThrow(
                        () -> new ResourceNotFoundException("Impossível liberar limite: Registro não encontrado."));

        if (userLimits.getUsedLimit().compareTo(input.getPaymentAmount()) < 0) {
            throw new BusinessException(
                    "Erro no processamento: O valor do pagamento é maior do que o limite utilizado atual.");
        }
        userLimits.setUsedLimit(userLimits.getUsedLimit().subtract(input.getPaymentAmount()));
        userLimitsRepository.save(userLimits);
        rabbitTemplate.convertAndSend("notification.exchange", "notification.released.rk", new NotificationReleasedDTO(customer.getEmail(), input.getPaymentAmount()));
        return toDto(userLimits);

    }

}
