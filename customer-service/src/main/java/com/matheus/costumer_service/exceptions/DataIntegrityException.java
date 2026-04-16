package com.matheus.costumer_service.exceptions;

public class DataIntegrityException extends RuntimeException {

    public DataIntegrityException(String mnsg) {
        super(mnsg);
    }
}
