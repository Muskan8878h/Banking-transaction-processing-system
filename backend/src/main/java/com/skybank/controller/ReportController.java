package com.skybank.controller;

import com.skybank.model.dto.ReportDTO;
import com.skybank.service.PerformanceTestService;
import com.skybank.service.ReportService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/reports")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Slf4j
public class ReportController {

    private final ReportService reportService;
    private final PerformanceTestService performanceTestService;

    @GetMapping("/top-accounts")
    public ResponseEntity<ReportDTO> getTopAccounts() {
        log.info("GET /api/reports/top-accounts");
        return ResponseEntity.ok(ReportDTO.builder()
            .reportType("TOP_ACCOUNTS_BY_BALANCE")
            .topAccounts(reportService.getTopAccounts(10))
            .build());
    }

    @GetMapping("/failed-transactions")
    public ResponseEntity<ReportDTO> getFailedTransactions() {
        log.info("GET /api/reports/failed-transactions");
        return ResponseEntity.ok(ReportDTO.builder()
            .reportType("FAILED_TRANSACTIONS_BY_REASON")
            .failedByReason(reportService.getFailedByReason())
            .build());
    }

    @GetMapping("/daily-summary")
    public ResponseEntity<ReportDTO> getDailySummary() {
        log.info("GET /api/reports/daily-summary");
        return ResponseEntity.ok(ReportDTO.builder()
            .reportType("DAILY_TRANSACTION_SUMMARY")
            .dailyByType(reportService.getDailyByType())
            .build());
    }

    @GetMapping("/active-accounts")
    public ResponseEntity<ReportDTO> getActiveAccounts() {
        log.info("GET /api/reports/active-accounts");
        return ResponseEntity.ok(ReportDTO.builder()
            .reportType("MOST_ACTIVE_ACCOUNTS")
            .activeAccounts(reportService.getActiveAccounts(1))
            .build());
    }

    @GetMapping("/customer/{customerId}/history")
    public ResponseEntity<ReportDTO> getCustomerHistory(@PathVariable Long customerId) {
        log.info("GET /api/reports/customer/{}/history", customerId);
        return ResponseEntity.ok(ReportDTO.builder()
            .reportType("CUSTOMER_TRANSACTION_HISTORY")
            .customerHistory(reportService.getCustomerHistory(customerId))
            .build());
    }

    @PostMapping("/performance-test")
    public ResponseEntity<ReportDTO> runPerformanceTest(
            @RequestParam(defaultValue = "100") int totalTransactions) {
        log.info("POST /api/reports/performance-test transactions={}", totalTransactions);
        return ResponseEntity.ok(ReportDTO.builder()
            .reportType("PERFORMANCE_TEST")
            .performanceResult(performanceTestService.runPerformanceTest(totalTransactions))
            .build());
    }
}
