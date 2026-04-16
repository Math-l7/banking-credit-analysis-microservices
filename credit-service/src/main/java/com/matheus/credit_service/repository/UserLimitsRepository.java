package com.matheus.credit_service.repository;

import java.util.Optional;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

import com.matheus.credit_service.model.UserLimits;

public interface UserLimitsRepository extends JpaRepository<UserLimits, UUID>{

    Optional<UserLimits> findByCustomerId(UUID customerId);

    boolean existsByCustomerId(UUID customerId);
    
}
