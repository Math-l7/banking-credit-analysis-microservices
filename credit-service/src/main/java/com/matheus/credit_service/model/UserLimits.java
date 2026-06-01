package com.matheus.credit_service.model;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class UserLimits {
    
    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;


    @Column(nullable = false, unique = true)
    private UUID customerId;

    @Column(nullable = false)
    private BigDecimal totalLimit;

    @Column(nullable = false)
    private BigDecimal usedLimit;


    public UserLimits(UUID customerId, BigDecimal totalLimit, BigDecimal usedLimit) {
        this.customerId = customerId;
        this.totalLimit = totalLimit;   
        this.usedLimit = usedLimit;
    }


}
