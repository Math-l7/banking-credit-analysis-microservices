package com.matheus.credit_service.exceptions;

public class ResourceNotFoundException extends RuntimeException{
    public ResourceNotFoundException(String mnsg) {
        super(mnsg);
    }
}
