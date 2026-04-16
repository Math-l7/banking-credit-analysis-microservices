package com.matheus.costumer_service.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CustomerUpdateDTO {
    @NotBlank(message = "O e-mail não pode estar em branco")
    @Email(message = "Formato de e-mail inválido")
    private String email;

    @NotBlank(message = "O celular não pode estar em branco")
    @Pattern(regexp = "\\d{10,11}", message = "O celular deve conter apenas números (10 ou 11 dígitos)")
    private String cellphoneNumber;

}
