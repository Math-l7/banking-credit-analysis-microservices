package com.matheus.costumer_service.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CustomerUpdateAdrresDTO {
@NotBlank(message = "O estado é obrigatório")
    private String state;

    @NotBlank(message = "A cidade é obrigatória")
    private String city;

    @NotBlank(message = "O país é obrigatório")
    private String country;

    @NotBlank(message = "O CEP é obrigatório")
    private String zipCode;
}
