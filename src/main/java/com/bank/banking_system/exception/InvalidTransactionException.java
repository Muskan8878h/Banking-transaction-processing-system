package com.bank.banking_system.exception;

public class InvalidTransactionException
        extends RuntimeException {

    // Creates an invalid-transaction error with a descriptive message.
    public InvalidTransactionException(String message) {
        super(message);
    }
}