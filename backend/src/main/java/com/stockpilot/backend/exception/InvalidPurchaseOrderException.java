package com.stockpilot.backend.exception;

public class InvalidPurchaseOrderException extends RuntimeException {
    public InvalidPurchaseOrderException(String message) {
        super(message);
    }
}
