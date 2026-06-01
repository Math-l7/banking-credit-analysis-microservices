package com.matheus.costumer_service.dto;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.hibernate.validator.constraints.br.CPF;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.PositiveOrZero;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@AllArgsConstructor
public class CustomerInputDTO {

@NotBlank(message = "O nome não pode estar em branco")
    private String name;

    @NotBlank(message = "O CPF é obrigatório")
    @CPF(message = "CPF em formato inválido")
    private String cpf;

    @NotBlank(message = "O e-mail é obrigatório")
    @Email(message = "Formato de e-mail inválido")
    private String email;

    @NotBlank(message = "O celular é obrigatório")
    @Pattern(regexp = "\\d{10,11}", message = "O celular deve conter apenas números (10 ou 11 dígitos)")
    private String cellphoneNumber;

    @NotNull(message = "O salário é obrigatório")
    @PositiveOrZero(message = "O salário deve ser maior ou igual a zero")
    private BigDecimal salary;

    @NotNull(message = "A data de nascimento é obrigatória")
    @Past(message = "A data de nascimento deve ser uma data passada")
    private LocalDate birthDate;

    @NotBlank(message = "O nome da mãe é obrigatório")
    private String motherName;

    @NotBlank(message = "O CEP é obrigatório")
    private String zipCode;

    @NotBlank(message = "A rua é obrigatória")
    private String street;

    @NotBlank(message = "O número é obrigatório")
    private String number;

    @NotBlank(message = "A cidade é obrigatória")
    private String city;

    @NotBlank(message = "O estado é obrigatório")
    private String state;

    @NotBlank(message = "O país é obrigatório")
    private String country;

}
