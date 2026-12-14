
package com.bank.banking_system.controller;

import com.bank.banking_system.service.ReportService;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reports")
@CrossOrigin(origins = "http://localhost:5173")
public class ReportController {

    private final ReportService reportService;

    // Connects report routes to the report service.
    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    // Rejects report requests from non-administrator users.
    private void checkAdmin(Authentication authentication) {
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(authority ->
                    authority.getAuthority().equals("ROLE_ADMIN"));

        if (!isAdmin) {
            throw new ResponseStatusException(
                    HttpStatus.FORBIDDEN,
                    "Only admin can access reports");
        }
    }

    // Returns the accounts with the most transaction activity.
    @GetMapping("/top-accounts")
    public List<Map<String, Object>> topAccounts(
            Authentication authentication) {
        checkAdmin(authentication);
        return reportService.getTopAccounts();
    }

    // Returns failed-transaction totals grouped by reason.
    @GetMapping("/failed-transactions")
    public List<Map<String, Object>> failedTransactions(
            Authentication authentication) {
        checkAdmin(authentication);
        return reportService.getFailedTransactions();
    }

    // Returns transaction totals grouped by day.
    @GetMapping("/daily-transactions")
    public List<Map<String, Object>> dailyTransactions(
            Authentication authentication) {
        checkAdmin(authentication);
        return reportService.getDailyTransactionReport();
    }

    // Returns accounts that exceed the transaction-count threshold.
    @GetMapping("/accounts-above-limit")
    public List<Map<String, Object>> accountsAboveLimit(
            @RequestParam(defaultValue = "5") int minimumTransactions,
            Authentication authentication) {
        checkAdmin(authentication);
        return reportService.getAccountsAboveTransactionLimit(
                minimumTransactions);
    }

    // Returns transaction history for the selected customer.
    @GetMapping("/customer/{customerId}")
    public List<Map<String, Object>> customerHistory(
            @PathVariable Long customerId,
            Authentication authentication) {
        checkAdmin(authentication);
        return reportService.getCustomerTransactionHistory(customerId);
    }
}
