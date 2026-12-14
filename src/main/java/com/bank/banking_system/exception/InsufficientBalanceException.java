package com.bank.banking_system.exception;

public class InsufficientBalanceException
        extends RuntimeException {

    // Creates an insufficient-balance error with a descriptive message.
    public InsufficientBalanceException(String message) {
        super(message);
    }
}