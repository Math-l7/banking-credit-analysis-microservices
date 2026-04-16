package com.matheus.costumer_service.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.matheus.costumer_service.enums.CustomerStatus;

import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "customers")
@Getter
@Setter
@NoArgsConstructor
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Column(nullable = false, unique = true, updatable = false)
    private String keycloakId;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false, unique = true, updatable = false, length = 11)
    private String cpf;

    @Column(nullable = false, unique = true)
    private String cellphoneNumber;

    @Column(nullable = false, unique = true)
    private String email;

    @Column(precision = 12, scale = 2)
    private BigDecimal salary;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CustomerStatus status = CustomerStatus.ACTIVE;

    @Column(nullable = false, updatable = false)
    private LocalDateTime createdAt;

    private LocalDate birthDate;
    private String motherName;

    private String zipCode;
    private String street;
    private String city;
    private String state;
    private String country;

    @PrePersist
    public void prePersist() {
        this.createdAt = LocalDateTime.now();
    }

    public Customer(String keycloakId, String name, String cpf, String cellphoneNumber,
            String email, BigDecimal salary) {
        this.keycloakId = keycloakId;
        this.name = name;
        this.cpf = cpf;
        this.cellphoneNumber = cellphoneNumber;
        this.email = email;
        this.salary = salary;
    }
}