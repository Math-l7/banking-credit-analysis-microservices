package com.matheus.credit_service.exceptions;

public class ConflictException extends RuntimeException{
    public ConflictException(String mnsg) {
        super(mnsg);
    }
}
