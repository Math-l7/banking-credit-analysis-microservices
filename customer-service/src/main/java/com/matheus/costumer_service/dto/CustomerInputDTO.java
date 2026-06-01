package com.matheus.costumer_service.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CustomerInputDTO {
    private String name;
    private String cpf;
    private String email;
    private String cellphoneNumber;
    private BigDecimal salary;
    private LocalDate birthDate;
    private String motherName;
    private String zipCode;
    private String street;
    private String number;
    private String city;
    private String state;
    private String country;

}
