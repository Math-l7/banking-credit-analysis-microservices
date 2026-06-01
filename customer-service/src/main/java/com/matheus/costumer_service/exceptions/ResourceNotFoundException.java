package com.matheus.costumer_service.exceptions;

public class ResourceNotFoundException extends RuntimeException {

    public ResourceNotFoundException(String mnsg) {
        super(mnsg);
    }
}
