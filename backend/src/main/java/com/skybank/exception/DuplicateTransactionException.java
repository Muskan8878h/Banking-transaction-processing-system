package com.skybank.exception;

import lombok.Getter;

@Getter
public class DuplicateTransactionException extends RuntimeException {

    private final String accountId;
    private final String transactionId;
    private final String errorCode = "DUPLICATE_TRANSACTION";

    public DuplicateTransactionException(String accountId, String transactionId, String message) {
        super(message);
        this.accountId = accountId;
        this.transactionId = transactionId;
    }
}
