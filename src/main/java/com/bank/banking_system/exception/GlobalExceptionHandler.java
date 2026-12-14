package com.bank.banking_system.exception;

import org.springframework.http.*;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestControllerAdvice
public class GlobalExceptionHandler {

    // Returns a failure response for insufficient account funds.
    @ExceptionHandler(InsufficientBalanceException.class)
    public ResponseEntity<?> insufficient(
            InsufficientBalanceException ex) {

        return ResponseEntity.badRequest().body(
            Map.of("status", "FAILED", "reason", ex.getMessage())
        );
    }

    // Returns a not-found response for a missing account.
    @ExceptionHandler(AccountNotFoundException.class)
    public ResponseEntity<?> accountNotFound(
            AccountNotFoundException ex) {

        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(
            Map.of("status", "REJECTED", "reason", ex.getMessage())
        );
    }

    // Returns a conflict response for a duplicate transaction.
    @ExceptionHandler(DuplicateTransactionException.class)
    public ResponseEntity<?> duplicate(
            DuplicateTransactionException ex) {

        return ResponseEntity.status(HttpStatus.CONFLICT).body(
            Map.of("status", "REJECTED", "reason", ex.getMessage())
        );
    }

    // Returns a bad-request response for invalid transaction input.
    @ExceptionHandler(InvalidTransactionException.class)
    public ResponseEntity<?> invalid(
            InvalidTransactionException ex) {

        return ResponseEntity.badRequest().body(
            Map.of("status", "REJECTED", "reason", ex.getMessage())
        );
    }
}