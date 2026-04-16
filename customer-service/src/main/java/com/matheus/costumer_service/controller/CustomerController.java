package com.matheus.costumer_service.controller;

import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import com.matheus.costumer_service.dto.CustomerInputDTO;
import com.matheus.costumer_service.dto.CustomerReturnDTO;
import com.matheus.costumer_service.dto.CustomerUpdateAdrresDTO;
import com.matheus.costumer_service.dto.CustomerUpdateDTO;
import com.matheus.costumer_service.service.CustomerService;

import lombok.RequiredArgsConstructor;

import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;

//Quando for configurar o keycloak, lembrar-se de que eh necessario criar um login e senha e deixar liberado os servicos, para que eles possam se comunicar (feignCllient)
//no Keycloak será necessário dizer que o servico de Credit tem permissão de pedir tokens sozinhos
@RestController
@RequestMapping("/customers")
@RequiredArgsConstructor
public class CustomerController {

    private final CustomerService customerService;

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public CustomerReturnDTO createCustomer(@RequestBody CustomerInputDTO input, @AuthenticationPrincipal Jwt jwt) {
        return customerService.createCustomer(input, jwt.getSubject());
    }

    @GetMapping("/me")
    @PreAuthorize("hasAnyRole('USER', 'ADMIN')")
    @ResponseStatus(HttpStatus.OK)
    public CustomerReturnDTO getMe(@AuthenticationPrincipal Jwt jwt) {
        return customerService.getMe(jwt.getSubject());
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('USER')")
    @ResponseStatus(HttpStatus.OK)
    public CustomerReturnDTO updateCustomer(@RequestBody CustomerUpdateDTO dto, @AuthenticationPrincipal Jwt jwt) {
        return customerService.updateCustomer(dto, jwt.getSubject());
    }

    @PutMapping("/me/address")
    @PreAuthorize("hasRole('USER')")
    @ResponseStatus(HttpStatus.OK)
    public CustomerReturnDTO updateAddress(@RequestBody CustomerUpdateAdrresDTO dto, @AuthenticationPrincipal Jwt jwt) {
        return customerService.updateAddress(jwt.getSubject(), dto);
    }

    @GetMapping("/all")
    @PreAuthorize("hasRole('ADMIN')")
    public List<CustomerReturnDTO> getAllCustomers() {
        return customerService.getAllCustomers();
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'USER')")
    public CustomerReturnDTO getCustomerById(@PathVariable UUID id) {
        return customerService.getCustomerById(id);
    }

    @GetMapping("/cpf")
    @PreAuthorize("hasRole('ADMIN')")
    public CustomerReturnDTO getCustomerByCpf(@RequestParam String cpf) {
        return customerService.getCustomerByCpf(cpf);
    }

    @PutMapping("/{id}/salary")
    @PreAuthorize("hasRole('ADMIN')")
    public CustomerReturnDTO updateSalary(@PathVariable UUID id, @RequestParam BigDecimal newSalary) {
        return customerService.updateSalary(id, newSalary);
    }

    @PatchMapping("/{id}/block")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void blockCustomer(@PathVariable UUID id) {
        customerService.blockCustomer(id);
    }

    @PatchMapping("/{id}/unblock")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void unblockCustomer(@PathVariable UUID id) {
        customerService.unblockCustomer(id);
    }

    @GetMapping("/exists-cpf")
    @PreAuthorize("hasRole('ADMIN')")
    public boolean customerExistsByCpf(@RequestParam String cpf) {
        return customerService.customerExistsByCpf(cpf);
    }

    @GetMapping("/exists-email")
    @PreAuthorize("hasRole('ADMIN')")
    public boolean customerExistsByEmail(@RequestParam String email) {
        return customerService.customerExistsByEmail(email);
    }

    @GetMapping("/exists-cellphone")
    @PreAuthorize("hasRole('ADMIN')")
    public boolean customerExistsByCellphoneNumber(@RequestParam String cellphoneNumber) {
        return customerService.existsByCellphoneNumber(cellphoneNumber);
    }
}