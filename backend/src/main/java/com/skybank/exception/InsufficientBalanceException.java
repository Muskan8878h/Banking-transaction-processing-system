package com.skybank.exception;

import lombok.Getter;

@Getter
public class InsufficientBalanceException extends RuntimeException {

    private final String accountId;
    private final String transactionId;
    private final String errorCode = "INSUFFICIENT_BALANCE";

    public InsufficientBalanceException(String accountId, String transactionId, String message) {
        super(message);
        this.accountId = accountId;
        this.transactionId = transactionId;
    }
}
