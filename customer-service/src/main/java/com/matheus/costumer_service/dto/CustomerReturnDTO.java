package com.matheus.costumer_service.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

import com.matheus.costumer_service.enums.CustomerStatus;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CustomerReturnDTO {

    private UUID id;
    private BigDecimal salary;
    private String name;
    private String email;
    private String cpf;
    private CustomerStatus status;
    private LocalDateTime createdAt;
    private LocalDate birthDate;
    private String motherName;
    private String zipCode;
    private String street;
    private String city;
    private String state;
    private String country;

}
