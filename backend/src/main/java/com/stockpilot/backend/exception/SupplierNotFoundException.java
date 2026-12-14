package com.stockpilot.backend.exception;

public class SupplierNotFoundException extends RuntimeException {

    public SupplierNotFoundException(String message)
    {
        super(message);
    }
}
