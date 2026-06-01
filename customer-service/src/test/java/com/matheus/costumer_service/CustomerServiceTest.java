package com.matheus.costumer_service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import com.matheus.costumer_service.dto.CustomerInputDTO;
import com.matheus.costumer_service.dto.CustomerReturnDTO;
import com.matheus.costumer_service.dto.CustomerUpdateAdrresDTO;
import com.matheus.costumer_service.dto.CustomerUpdateDTO;
import com.matheus.costumer_service.enums.CustomerStatus;
import com.matheus.costumer_service.exceptions.BusinessException;
import com.matheus.costumer_service.exceptions.DataIntegrityException;
import com.matheus.costumer_service.exceptions.ResourceNotFoundException;
import com.matheus.costumer_service.model.Customer;
import com.matheus.costumer_service.repository.CustomerRepository;
import com.matheus.costumer_service.service.CustomerService;

@ExtendWith(MockitoExtension.class)
public class CustomerServiceTest {

    @Mock
    private CustomerRepository customerRepository;

    @InjectMocks
    private CustomerService customerService;

    private UUID customerId;
    private String keyCloakId;
    private Customer customer;
    private CustomerInputDTO customerInputDTO;
    private CustomerUpdateDTO customerUpdateDTO;
    private CustomerUpdateAdrresDTO customerUpdateAdrresDTO;

    @BeforeEach
    void setUp() {
        customerId = UUID.fromString("a1b2c3d4-e5f6-7a8b-9c0d-1e2f3a4b5c6d");
        keyCloakId = "keycloak-user-123";

        customer = new Customer(
                keyCloakId,
                "Matheus Silva",
                "12345678901",
                "11999998888",
                "matheus@email.com",
                new BigDecimal("5000.00"));
        customer.setId(customerId);
        customer.setStatus(CustomerStatus.ACTIVE);
        customer.setBirthDate(LocalDate.now().minusYears(25));
        customer.setMotherName("Maria Silva");
        customer.setZipCode("12345-678");
        customer.setStreet("Rua das Flores, 123");
        customer.setCity("São Paulo");
        customer.setState("SP");
        customer.setCountry("Brasil");
        customer.setCreatedAt(LocalDateTime.now());

        customerInputDTO = new CustomerInputDTO(
                "Matheus Silva",
                "12345678901",
                "matheus@email.com",
                "11999998888",
                new BigDecimal("5000.00"),
                LocalDate.now().minusYears(25),
                "Maria Silva",
                "12345-678",
                "Rua das Flores",
                "123",
                "São Paulo",
                "SP",
                "Brasil");

        customerUpdateDTO = new CustomerUpdateDTO(
                "novo_email@email.com",
                "11988887777");

        customerUpdateAdrresDTO = new CustomerUpdateAdrresDTO(
                "RJ",
                "Rio de Janeiro",
                "Brasil",
                "20000-000");
    }


    @Test
    public void createCustomerTest_Success() {
        when(customerRepository.existsByCpf(customerInputDTO.getCpf())).thenReturn(false);
        when(customerRepository.existsByKeyCloakId(keyCloakId)).thenReturn(false);
        when(customerRepository.existsByEmail(customerInputDTO.getEmail())).thenReturn(false);

        CustomerReturnDTO result = customerService.createCustomer(customerInputDTO, keyCloakId);

        assertEquals(result.getEmail(), customerInputDTO.getEmail());
        assertEquals(result.getCpf(), customerInputDTO.getCpf());
        assertEquals(result.getName(), customerInputDTO.getName());

        verify(customerRepository).save(any());
    }

    @Test
    public void createCustomerTest_WhenAlreadyExistsByCpf() {
        when(customerRepository.existsByCpf(customerInputDTO.getCpf())).thenReturn(true);

        assertThrows(DataIntegrityException.class, () -> customerService.createCustomer(customerInputDTO, keyCloakId));
    }

    @Test
    public void createCustomerTest_WhenAlreadyExistsByKeyCloak() {
        when(customerRepository.existsByCpf(customerInputDTO.getCpf())).thenReturn(false);
        when(customerRepository.existsByKeyCloakId(keyCloakId)).thenReturn(true);

        assertThrows(DataIntegrityException.class, () -> customerService.createCustomer(customerInputDTO, keyCloakId));
    }

    @Test
    public void createCustomerTest_WhenAlreadyExistsByEmail() {
        when(customerRepository.existsByCpf(customerInputDTO.getCpf())).thenReturn(false);
        when(customerRepository.existsByKeyCloakId(keyCloakId)).thenReturn(false);
        when(customerRepository.existsByEmail(customerInputDTO.getEmail())).thenReturn(true);

        assertThrows(DataIntegrityException.class, () -> customerService.createCustomer(customerInputDTO, keyCloakId));
    }

    @Test
    public void createCustomerTest_WhenIsntAdult() {
        when(customerRepository.existsByCpf(customerInputDTO.getCpf())).thenReturn(false);
        when(customerRepository.existsByKeyCloakId(keyCloakId)).thenReturn(false);
        when(customerRepository.existsByEmail(customerInputDTO.getEmail())).thenReturn(false);

        customerInputDTO.setBirthDate(LocalDate.now().minusYears(16));

        assertThrows(DataIntegrityException.class, () -> customerService.createCustomer(customerInputDTO, keyCloakId));
    }


    @Test
    public void updateCustomerTest_Success() {
        when(customerRepository.findByKeyCloakId(keyCloakId)).thenReturn(Optional.of(customer));
        when(customerRepository.existsByEmail(customerUpdateDTO.getEmail())).thenReturn(false);
        when(customerRepository.existsBycellphoneNumber(customerUpdateDTO.getCellphoneNumber())).thenReturn(false);

        CustomerReturnDTO result = customerService.updateCustomer(customerUpdateDTO, keyCloakId);

        assertEquals(result.getEmail(), customerUpdateDTO.getEmail());
        verify(customerRepository).save(any());
    }

    @Test
    public void updateCustomerTest_WhenCustomerIsBlocked() {
        when(customerRepository.findByKeyCloakId(keyCloakId)).thenReturn(Optional.of(customer));
        customer.setStatus(CustomerStatus.BLOCKED);

        assertThrows(BusinessException.class, () -> customerService.updateCustomer(customerUpdateDTO, keyCloakId));
    }

    @Test
    public void updateCustomerTest_WhenEmailAlreadyExists() {
        when(customerRepository.findByKeyCloakId(keyCloakId)).thenReturn(Optional.of(customer));
        when(customerRepository.existsByEmail(customerUpdateDTO.getEmail())).thenReturn(true);

        assertThrows(BusinessException.class, () -> customerService.updateCustomer(customerUpdateDTO, keyCloakId));
    }

    @Test
    public void updateCustomerTest_WhenCellphoneAlreadyExists() {
        when(customerRepository.findByKeyCloakId(keyCloakId)).thenReturn(Optional.of(customer));
        when(customerRepository.existsByEmail(customerUpdateDTO.getEmail())).thenReturn(false);
        when(customerRepository.existsBycellphoneNumber(customerUpdateDTO.getCellphoneNumber())).thenReturn(true);

        assertThrows(BusinessException.class, () -> customerService.updateCustomer(customerUpdateDTO, keyCloakId));
    }

    @Test
    public void updateCustomerTest_WhenKeyCloakIdNotFound() {
        when(customerRepository.findByKeyCloakId(keyCloakId)).thenReturn(Optional.empty());

        assertThrows(ResourceNotFoundException.class, () -> customerService.updateCustomer(customerUpdateDTO, keyCloakId));
    }


    @Test
    public void updateAddressTest_Success() {
        when(customerRepository.findByKeyCloakId(keyCloakId)).thenReturn(Optional.of(customer));

        CustomerReturnDTO result = customerService.updateAddress(keyCloakId, customerUpdateAdrresDTO);

        assertEquals(result.getState(), customerUpdateAdrresDTO.getState());
        assertEquals(result.getCity(), customerUpdateAdrresDTO.getCity());
        assertEquals(result.getCountry(), customerUpdateAdrresDTO.getCountry());
        assertEquals(result.getZipCode(), customerUpdateAdrresDTO.getZipCode());
        verify(customerRepository).save(any());
    }


    @Test
    public void updateSalaryTest_Success() {
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        BigDecimal newSalary = new BigDecimal("7500.00");

        CustomerReturnDTO result = customerService.updateSalary(customerId, newSalary);

        assertEquals(result.getSalary(), newSalary);
        verify(customerRepository).save(any());
    }

    @Test
    public void updateSalaryTest_WhenSalaryIsNegative() {
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));
        BigDecimal invalidSalary = new BigDecimal("-100.00");

        assertThrows(BusinessException.class, () -> customerService.updateSalary(customerId, invalidSalary));
    }

    @Test
    public void updateSalaryTest_WhenIdNotFound() {
        when(customerRepository.findById(customerId)).thenReturn(Optional.empty());
        BigDecimal newSalary = new BigDecimal("7500.00");

        assertThrows(ResourceNotFoundException.class, () -> customerService.updateSalary(customerId, newSalary));
    }


    @Test
    public void blockCustomerTest_Success() {
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));

        customerService.blockCustomer(customerId);

        assertEquals(CustomerStatus.BLOCKED, customer.getStatus());
        verify(customerRepository).save(customer);
    }

    @Test
    public void unblockCustomerTest_Success() {
        customer.setStatus(CustomerStatus.BLOCKED);
        when(customerRepository.findById(customerId)).thenReturn(Optional.of(customer));

        customerService.unblockCustomer(customerId);

        assertEquals(CustomerStatus.ACTIVE, customer.getStatus());
        verify(customerRepository).save(customer);
    }
}