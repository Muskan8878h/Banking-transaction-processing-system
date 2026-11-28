package com.skybank.controller;

import com.skybank.model.dto.TransactionRequest;
import com.skybank.model.dto.TransactionResponse;
import com.skybank.service.TransactionService;
import com.skybank.util.TransactionIdGenerator;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/transactions")
@RequiredArgsConstructor
@Slf4j
public class TransactionController {

    private final TransactionService transactionService;

    @PostMapping("/deposit")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    public ResponseEntity<TransactionResponse> deposit(@Valid @RequestBody TransactionRequest request) {
        if (request.getTransactionId() == null || request.getTransactionId().isBlank()) {
            request = TransactionRequest.builder()
                .transactionId(TransactionIdGenerator.generate())
                .sourceAccountId(request.getSourceAccountId())
                .destinationAccountId(request.getDestinationAccountId())
                .amount(request.getAmount())
                .type("DEPOSIT")
                .build();
        }
        log.info("POST /api/transactions/deposit txnId={} account={} amount={}", request.getTransactionId(), request.getSourceAccountId(), request.getAmount());
        return ResponseEntity.ok(transactionService.process(request));
    }

    @PostMapping("/withdraw")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    public ResponseEntity<TransactionResponse> withdraw(@Valid @RequestBody TransactionRequest request) {
        if (request.getTransactionId() == null || request.getTransactionId().isBlank()) {
            request = TransactionRequest.builder()
                .transactionId(TransactionIdGenerator.generate())
                .sourceAccountId(request.getSourceAccountId())
                .destinationAccountId(request.getDestinationAccountId())
                .amount(request.getAmount())
                .type("WITHDRAWAL")
                .build();
        }
        log.info("POST /api/transactions/withdraw txnId={} account={} amount={}", request.getTransactionId(), request.getSourceAccountId(), request.getAmount());
        return ResponseEntity.ok(transactionService.process(request));
    }

    @PostMapping("/transfer")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    public ResponseEntity<TransactionResponse> transfer(@Valid @RequestBody TransactionRequest request) {
        if (request.getTransactionId() == null || request.getTransactionId().isBlank()) {
            request = TransactionRequest.builder()
                .transactionId(TransactionIdGenerator.generate())
                .sourceAccountId(request.getSourceAccountId())
                .destinationAccountId(request.getDestinationAccountId())
                .amount(request.getAmount())
                .type("TRANSFER")
                .build();
        }
        log.info("POST /api/transactions/transfer txnId={} from={} to={} amount={}", request.getTransactionId(), request.getSourceAccountId(), request.getDestinationAccountId(), request.getAmount());
        return ResponseEntity.ok(transactionService.process(request));
    }

    @GetMapping("/account/{accountId}")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    public ResponseEntity<List<TransactionResponse>> getByAccount(@PathVariable String accountId) {
        return ResponseEntity.ok(transactionService.getTransactionsByAccountId(accountId));
    }

    @GetMapping("/customer/{customerId}")
    @PreAuthorize("hasAnyRole('CUSTOMER','ADMIN')")
    public ResponseEntity<List<TransactionResponse>> getByCustomer(@PathVariable Long customerId) {
        return ResponseEntity.ok(transactionService.getTransactionsByCustomerId(customerId));
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<List<TransactionResponse>> getAll() {
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }
}
