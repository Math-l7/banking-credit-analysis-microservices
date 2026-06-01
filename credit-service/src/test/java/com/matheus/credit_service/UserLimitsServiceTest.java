package com.matheus.credit_service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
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
import com.matheus.credit_service.dto.PaymentRequestDTO;
import com.matheus.credit_service.dto.TransactionRequestDTO;
import com.matheus.credit_service.dto.UserLimitsInputDTO;
import com.matheus.credit_service.dto.UserLimitsReturnDTO;
import com.matheus.credit_service.exceptions.BusinessException;
import com.matheus.credit_service.exceptions.ResourceNotFoundException;
import com.matheus.credit_service.model.UserLimits;
import com.matheus.credit_service.repository.UserLimitsRepository;
import com.matheus.credit_service.service.UserLimitsService;

@ExtendWith(MockitoExtension.class)
public class UserLimitsServiceTest {

    @Mock
    private UserLimitsRepository userLimitsRepository;

    @Mock
    private RabbitTemplate rabbitTemplate;

    @Mock
    private CustomerClient customerClient;

    @InjectMocks
    private UserLimitsService userLimitsService;

    // Massa de dados para os testes
    private UUID customerId;
    private UUID userLimitsId;
    private UserLimits userLimits;
    private CustomerReturnDTO customerReturnDTO;
    private UserLimitsInputDTO userLimitsInputDTO;
    private TransactionRequestDTO transactionRequestDTO;
    private PaymentRequestDTO paymentRequestDTO;

    @BeforeEach
    void setUp() {
        customerId = UUID.fromString("b2c3d4e5-f6a7-8b9c-0d1e-2f3a4b5c6d7e");
        userLimitsId = UUID.fromString("1a2b3c4d-5e6f-7a8b-9c0d-1e2f3a4b5c6d");

        userLimits = new UserLimits(
            customerId,
            new BigDecimal("5000.00"),
            new BigDecimal("1000.00") 
        );
        userLimits.setId(userLimitsId);

        customerReturnDTO = new CustomerReturnDTO();
        customerReturnDTO.setName("Matheus Silva");
        customerReturnDTO.setEmail("matheus@email.com");
        customerReturnDTO.setSalary(new BigDecimal("5000.00"));

        userLimitsInputDTO = new UserLimitsInputDTO(
            customerId,
            new BigDecimal("2000.00")
        );

        transactionRequestDTO = new TransactionRequestDTO(
            customerId,
            new BigDecimal("1500.00")
        );
        paymentRequestDTO = new PaymentRequestDTO(
            customerId,
            new BigDecimal("500.00")
        );
    }


    @Test
    public void getOrCreateLimitTest_SuccessWhenAlreadyExists() {
        when(userLimitsRepository.findByCustomerId(customerId)).thenReturn(Optional.of(userLimits));

        UserLimitsReturnDTO result = userLimitsService.getOrCreateLimit(userLimitsInputDTO);

        assertEquals(result.getCustomerId(), userLimitsInputDTO.getCustomerId());
        verify(userLimitsRepository).save(any());
    }

    @Test
    public void getOrCreateLimitTest_SuccessWhenDoesntExists() {
        when(userLimitsRepository.findByCustomerId(customerId)).thenReturn(Optional.empty());

        UserLimitsReturnDTO result = userLimitsService.getOrCreateLimit(userLimitsInputDTO);

        assertEquals(result.getCustomerId(), userLimitsInputDTO.getCustomerId());
        verify(userLimitsRepository).save(any());
    }


    @Test
    public void findByCustomerIdTest_Success() {
        when(userLimitsRepository.findByCustomerId(customerId)).thenReturn(Optional.of(userLimits));

        UserLimitsReturnDTO result = userLimitsService.findByCustomerId(customerId);
        assertEquals(result.getCustomerId(), customerId);
    }

    @Test
    public void findByCustomerId_WhenNotFound() {
        when(userLimitsRepository.findByCustomerId(customerId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userLimitsService.findByCustomerId(customerId));
    }


    @Test
    public void consumeLimitTest_Success() {
        when(customerClient.getCustomerById(customerId)).thenReturn(customerReturnDTO);
        when(userLimitsRepository.findByCustomerId(customerId)).thenReturn(Optional.of(userLimits));

        UserLimitsReturnDTO result = userLimitsService.consumeLimit(transactionRequestDTO);

        assertEquals(result.getCustomerId(), transactionRequestDTO.getCustomerId());
        
        BigDecimal expectedAvailableLimit = new BigDecimal("2500.00");
        assertEquals(result.getAvailableLimit(), expectedAvailableLimit);

        verify(userLimitsRepository).save(any());
    }

    @Test
    public void consumeLimitTest_WhenUserLimitsNotFound() {
        when(customerClient.getCustomerById(customerId)).thenReturn(customerReturnDTO);
        when(userLimitsRepository.findByCustomerId(customerId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userLimitsService.consumeLimit(transactionRequestDTO));
    }

    @Test
    public void consumeLimitTest_WhenLimitIsInsufficient() {
        when(customerClient.getCustomerById(customerId)).thenReturn(customerReturnDTO);
        when(userLimitsRepository.findByCustomerId(customerId)).thenReturn(Optional.of(userLimits));

        transactionRequestDTO.setTransactionAmount(new BigDecimal("4500.00"));

        assertThrows(BusinessException.class, () -> userLimitsService.consumeLimit(transactionRequestDTO));
    }


    @Test
    public void releaseUsedLimitTest_Success() {
        when(customerClient.getCustomerById(customerId)).thenReturn(customerReturnDTO);
        when(userLimitsRepository.findByCustomerId(customerId)).thenReturn(Optional.of(userLimits));

        UserLimitsReturnDTO result = userLimitsService.releaseUsedLimit(paymentRequestDTO);

        assertEquals(result.getCustomerId(), paymentRequestDTO.getCustomerId());
        assertEquals(result.getUsedLimit(), new BigDecimal("500.00"));

        verify(userLimitsRepository).save(any());
    }

    @Test
    public void releaseUsedLimitTest_WhenUserLimitsNotFound() {
        when(customerClient.getCustomerById(customerId)).thenReturn(customerReturnDTO);
        when(userLimitsRepository.findByCustomerId(customerId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> userLimitsService.releaseUsedLimit(paymentRequestDTO));
    }

    @Test
    public void releaseUsedLimitTest_WhenPaymentAmountIsHigherThanUsedLimit() {
        when(customerClient.getCustomerById(customerId)).thenReturn(customerReturnDTO);
        when(userLimitsRepository.findByCustomerId(customerId)).thenReturn(Optional.of(userLimits));

        paymentRequestDTO.setPaymentAmount(new BigDecimal("1500.00"));

        assertThrows(BusinessException.class, () -> userLimitsService.releaseUsedLimit(paymentRequestDTO));
    }
}