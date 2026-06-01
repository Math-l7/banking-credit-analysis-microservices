package com.matheus.costumer_service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CustomerUpdateAdrresDTO {
    private String state;
    private String city;
    private String country;
    private String zipCode;
}
