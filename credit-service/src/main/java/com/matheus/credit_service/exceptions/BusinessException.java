package com.matheus.credit_service.exceptions;

public class BusinessException extends RuntimeException{
    public BusinessException(String mnsg) {
        super(mnsg);
    }
}
