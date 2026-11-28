package com.skybank.exception;

import lombok.Getter;

@Getter
public class AccountNotFoundException extends RuntimeException {

    private final String accountId;
    private final String transactionId;
    private final String errorCode = "ACCOUNT_NOT_FOUND";

    public AccountNotFoundException(String accountId) {
        this(accountId, "N/A", "Account not found: " + accountId);
    }

    public AccountNotFoundException(String accountId, String transactionId) {
        this(accountId, transactionId, "Account not found: " + accountId);
    }

    public AccountNotFoundException(String accountId, String transactionId, String message) {
        super(message);
        this.accountId = accountId;
        this.transactionId = transactionId;
    }
}
