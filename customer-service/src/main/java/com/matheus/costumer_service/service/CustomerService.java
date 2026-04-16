package com.matheus.costumer_service.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.Period;
import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class CustomerService {

    private final CustomerRepository customerRepository;

    private Customer findCustomer(UUID id) {
        return customerRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Id inválido."));
    }

    private Customer findCustomerByKeyCloakId(String keyCloakId) {
        return customerRepository.findByKeyCloakId(keyCloakId)
                .orElseThrow(() -> new ResourceNotFoundException("KeyCloakId inválido."));
    }

    public boolean isAdult(LocalDate birthDate) {
        return Period.between(birthDate, LocalDate.now()).getYears() >= 18;
    }

    public CustomerReturnDTO toDTO(Customer customer) {
        return new CustomerReturnDTO(customer.getId(), customer.getSalary(), customer.getName(), customer.getEmail(),
                customer.getCpf(), customer.getStatus(),
                customer.getCreatedAt(), customer.getBirthDate(), customer.getMotherName(), customer.getZipCode(),
                customer.getStreet(), customer.getCity(), customer.getState(), customer.getCountry());
    }

    //

    @Transactional
    public CustomerReturnDTO createCustomer(CustomerInputDTO input, String keyCloakId) {
        if (customerRepository.existsByCpf(input.getCpf())) {
            throw new DataIntegrityException("CPF já cadastrado.");
        }
        if (customerRepository.existsByKeyCloakId(keyCloakId)) {
            throw new DataIntegrityException("Customer já cadastrado");
        }

        if (customerRepository.existsByEmail(input.getEmail())) {
            throw new DataIntegrityException("Email já cadastrado.");
        }

        if (!isAdult(input.getBirthDate())) {
            throw new DataIntegrityException("O cliente deve ser maior de idade.");
        }

        Customer customer = new Customer(keyCloakId, input.getName(), input.getCpf(), input.getCellphoneNumber(),
                input.getEmail(), input.getSalary());

        customer.setBirthDate(input.getBirthDate());
        customer.setCity(input.getCity());
        customer.setCountry(input.getCountry());
        customer.setCreatedAt(LocalDateTime.now());
        customer.setMotherName(input.getMotherName());
        customer.setZipCode(input.getZipCode());
        customer.setStreet(input.getStreet());
        customer.setState(input.getState());

        customerRepository.save(customer);
        return toDTO(customer);


    }

    @Transactional
    public CustomerReturnDTO updateCustomer(CustomerUpdateDTO dto, String keyCloakId) {
        Customer customer = findCustomerByKeyCloakId(keyCloakId);

        if (customer.getStatus().equals(CustomerStatus.BLOCKED)) {
            throw new BusinessException("Conta bloqueada.");
        }

        if (dto.getEmail() != null && !customer.getEmail().equals(dto.getEmail())) {
            if (customerRepository.existsByEmail(dto.getEmail())) {
                throw new BusinessException("Email já cadastrado.");
            }

            customer.setEmail(dto.getEmail());
        }
        if (dto.getCellphoneNumber() != null) {
            if (customerRepository.existsBycellphoneNumber(dto.getCellphoneNumber())) {
                throw new BusinessException("Número de celular já cadastrado.");
            }
            customer.setCellphoneNumber(dto.getCellphoneNumber());
        }

        customerRepository.save(customer);
        return toDTO(customer);

    }

    @Transactional
    public CustomerReturnDTO updateAddress(String keyCloakId, CustomerUpdateAdrresDTO dto) {
        Customer customer = findCustomerByKeyCloakId(keyCloakId);

        if (dto.getCountry() != null) {
            customer.setCountry(dto.getCountry());
        }
        if (dto.getCity() != null) {
            customer.setCity(dto.getCity());
        }
        if (dto.getState() != null) {
            customer.setState(dto.getState());
        }
        if (dto.getZipCode() != null) {
            customer.setZipCode(dto.getZipCode());
        }

        customerRepository.save(customer);
        return toDTO(customer);


    }

    @Transactional
    public CustomerReturnDTO updateSalary(UUID id, BigDecimal newSalary) {
        Customer customer = findCustomer(id);

        if (newSalary.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("Salário incompatível.");
        }

        customer.setSalary(newSalary);
        customerRepository.save(customer);
        return toDTO(customer);

    }

    public CustomerReturnDTO getMe(String keyCloakId) {
        Customer customer = findCustomerByKeyCloakId(keyCloakId);

        return toDTO(customer);
    }

    public CustomerReturnDTO getCustomerById(UUID id) {
        Customer customer = findCustomer(id);

        return toDTO(customer);
    }

    public CustomerReturnDTO getCustomerByCpf(String cpf) {
        Customer customer = customerRepository.findByCpf(cpf)
                .orElseThrow(() -> new ResourceNotFoundException("Cpf inválido."));

        return toDTO(customer);
    }

    public CustomerStatus getCustomerStatus(UUID id) {
        Customer customer = findCustomer(id);

        return customer.getStatus();
    }

    public List<CustomerReturnDTO> getAllCustomers() {
        return customerRepository.findAll().stream().map(c -> toDTO(c)).toList();
    }

    public boolean customerExistsByCpf(String cpf) {
        return customerRepository.existsByCpf(cpf);
    }

    public boolean customerExistsByEmail(String email) {
        return customerRepository.existsByEmail(email);
    }

    public boolean existsByCellphoneNumber(String cellphoneNumber) {
        return customerRepository.existsBycellphoneNumber(cellphoneNumber);
    }

    @Transactional
    public void blockCustomer(UUID id) {
        Customer customer = findCustomer(id);

        customer.setStatus(CustomerStatus.BLOCKED);
        customerRepository.save(customer);

        // sendNotification
    }

    @Transactional
    public void unblockCustomer(UUID id) {
        Customer customer = findCustomer(id);

        customer.setStatus(CustomerStatus.ACTIVE);
        customerRepository.save(customer);

    }

}
