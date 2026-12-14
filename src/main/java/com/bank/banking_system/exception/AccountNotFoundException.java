package com.bank.banking_system.exception;

public class AccountNotFoundException
        extends RuntimeException {

    // Creates an account-not-found error with a descriptive message.
    public AccountNotFoundException(String message) {
        super(message);
    }
}