package com.matheus.costumer_service.dto;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CustomerUpdateDTO {
    private String email;
    private String cellphoneNumber;

}
