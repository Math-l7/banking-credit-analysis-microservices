package com.matheus.costumer_service.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.matheus.costumer_service.model.Customer;

public interface CustomerRepository extends JpaRepository<Customer, UUID> {

    Optional<Customer> findByCpf(String cpf);

    Optional<Customer> findByKeyCloakId(String keyCloakId);

    boolean existsByCpf(String cpf);

    boolean existsByKeyCloakId(String keyCloakId);

    boolean existsByEmail(String email);

    boolean existsBycellphoneNumber(String cellphoneNumber);

}
