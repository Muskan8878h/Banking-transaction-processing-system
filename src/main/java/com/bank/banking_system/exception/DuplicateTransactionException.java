package com.bank.banking_system.exception;

public class DuplicateTransactionException 
    extends RuntimeException {
        // Creates a duplicate-transaction error with a descriptive message.
        public DuplicateTransactionException(String message) {
        super(message);
    }
}
