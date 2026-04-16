package com.matheus.credit_service.client;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class CustomerReturnDTO {
    private String name;
    private String email;
    private BigDecimal salary;
    private CustomerStatus status;
}
