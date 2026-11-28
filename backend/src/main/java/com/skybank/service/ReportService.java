package com.skybank.service;

import com.skybank.model.entity.Customer;
import com.skybank.model.entity.Account;
import com.skybank.model.entity.Transaction;
import com.skybank.model.dto.ReportDTO;
import com.skybank.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class ReportService {

    private final AccountRepository accountRepository;
    private final TransactionRepository transactionRepository;
    private final FailedTransactionRepository failedTransactionRepository;
    private final CustomerRepository customerRepository;

    @Transactional(readOnly = true)
    public List<ReportDTO.AccountSummary> getTopAccounts(int limit) {
        return accountRepository.findAllOrderByBalanceDesc().stream()
            .limit(limit)
            .map(a -> ReportDTO.AccountSummary.builder()
                .accountId(a.getAccountId())
                .customerName(a.getCustomer().getName())
                .balance(a.getBalance())
                .transactionCount(accountRepository.countTransactionsByAccountId(a.getAccountId()))
                .build())
            .collect(Collectors.toList());
    }

    @Transactional(readOnly = true)
    public List<ReportDTO.FailureReasonSummary> getFailedByReason() {
        List<Object[]> raw = failedTransactionRepository.findFailureSummaryByReason();
        List<ReportDTO.FailureReasonSummary> result = new ArrayList<>();
        for (Object[] row : raw) {
            result.add(ReportDTO.FailureReasonSummary.builder()
                .reason(row[0] != null ? row[0].toString() : "UNKNOWN")
                .count(((Number) row[1]).longValue())
                .build());
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<ReportDTO.DailyTypeSummary> getDailyByType() {
        List<Object[]> raw = transactionRepository.findDailySummaryByTypeAll();
        List<ReportDTO.DailyTypeSummary> result = new ArrayList<>();
        for (Object[] row : raw) {
            result.add(ReportDTO.DailyTypeSummary.builder()
                .type(row[0] != null ? row[0].toString() : "UNKNOWN")
                .date(row[1] != null ? row[1].toString() : "UNKNOWN")
                .count(((Number) row[2]).longValue())
                .totalAmount(row[3] != null ? new BigDecimal(row[3].toString()) : BigDecimal.ZERO)
                .build());
        }
        return result;
    }

    @Transactional(readOnly = true)
    public List<ReportDTO.ActiveAccountSummary> getActiveAccounts(int minTransactions) {
        List<Account> all = accountRepository.findAll();
        List<ReportDTO.ActiveAccountSummary> result = new ArrayList<>();
        for (Account a : all) {
            long count = accountRepository.countTransactionsByAccountId(a.getAccountId());
            if (count >= minTransactions) {
                result.add(ReportDTO.ActiveAccountSummary.builder()
                    .accountId(a.getAccountId())
                    .customerName(a.getCustomer() != null ? a.getCustomer().getName() : "N/A")
                    .transactionCount(count)
                    .balance(a.getBalance())
                    .build());
            }
        }
        result.sort((a, b) -> Long.compare(b.getTransactionCount(), a.getTransactionCount()));
        return result;
    }

    @Transactional(readOnly = true)
    public List<ReportDTO.TransactionHistorySummary> getCustomerHistory(Long customerId) {
        List<Transaction> txns = transactionRepository.findByCustomerId(customerId);
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");
        return txns.stream().map(t -> ReportDTO.TransactionHistorySummary.builder()
            .transactionId(t.getTransactionId())
            .type(t.getType().name())
            .status(t.getStatus().name())
            .amount(t.getAmount())
            .sourceAccountId(t.getSourceAccountId())
            .destinationAccountId(t.getDestinationAccountId())
            .createdAt(t.getCreatedAt() != null ? t.getCreatedAt().format(fmt) : "")
            .build())
            .collect(Collectors.toList());
    }
}
