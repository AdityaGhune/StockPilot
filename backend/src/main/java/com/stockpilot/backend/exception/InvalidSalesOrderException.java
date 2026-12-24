package com.stockpilot.backend.exception;

public class InvalidSalesOrderException extends RuntimeException {
    public InvalidSalesOrderException(String message) {
        super(message);
    }
}
