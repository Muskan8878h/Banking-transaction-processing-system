// package com.skybank.exception;

// import lombok.Getter;

// @Getter
// public class InvalidTransactionException extends RuntimeException {

//     private final String accountId;
//     private final String transactionId;
//     private final String errorCode = "INVALID_TRANSACTION";

//     public InvalidTransactionException(String message, String transactionId, String accountId) {
//         super(message);
//         this.accountId = accountId;
//         this.transactionId = transactionId;
//     }
//         super(message);
//         this.accountId = accountId;
//         this.transactionId = transactionId;
//     }
// }



package com.skybank.exception;

import lombok.Getter;

@Getter
public class InvalidTransactionException extends RuntimeException {

    private final String accountId;
    private final String transactionId;
    private final String errorCode = "INVALID_TRANSACTION";

    public InvalidTransactionException(String message, String transactionId, String accountId) {
        super(message);
        this.accountId = accountId;
        this.transactionId = transactionId;
    }
}