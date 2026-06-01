package com.matheus.costumer_service.exceptions;

public class BusinessException extends RuntimeException {

    public BusinessException(String mnsg) {
        super(mnsg);
    }

}
