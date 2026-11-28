package com.skybank.controller;

import com.skybank.model.dto.AccountDTO;
import com.skybank.model.dto.TransactionResponse;
import com.skybank.model.entity.Account;
import com.skybank.model.entity.Customer;
import com.skybank.repository.CustomerRepository;
import com.skybank.service.AccountService;
import com.skybank.service.AuthService;
import com.skybank.service.TransactionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
@PreAuthorize("hasRole('ADMIN')")
@RequiredArgsConstructor
@Slf4j
public class AdminController {

    private final CustomerRepository customerRepository;
    private final AccountService accountService;
    private final TransactionService transactionService;
    private final AuthService authService;

    @GetMapping("/customers")
    public ResponseEntity<List<Customer>> getAllCustomers() {
        log.debug("GET /api/admin/customers");
        List<Customer> customers = customerRepository.findAll();
        // Clear passwords before sending
        customers.forEach(c -> c.setPassword(null));
        return ResponseEntity.ok(customers);
    }

    @GetMapping("/customers/{customerId}")
    public ResponseEntity<Customer> getCustomer(@PathVariable Long customerId) {
        return customerRepository.findById(customerId)
            .map(c -> { c.setPassword(null); return ResponseEntity.ok(c); })
            .orElse(ResponseEntity.notFound().build());
    }

    @PatchMapping("/customers/{customerId}/status")
    public ResponseEntity<Map<String, String>> toggleCustomerStatus(@PathVariable Long customerId) {
        return customerRepository.findById(customerId)
            .map(c -> {
                c.setActive(!c.isActive());
                customerRepository.save(c);
                log.info("Admin toggled customer {} active={}", customerId, c.isActive());
                return ResponseEntity.ok(Map.of("status", c.isActive() ? "ACTIVE" : "INACTIVE"));
            })
            .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/accounts")
    public ResponseEntity<List<AccountDTO>> getAllAccounts() {
        return ResponseEntity.ok(accountService.getAllAccounts());
    }

    @GetMapping("/transactions")
    public ResponseEntity<List<TransactionResponse>> getAllTransactions() {
        return ResponseEntity.ok(transactionService.getAllTransactions());
    }

    @GetMapping("/stats")
    public ResponseEntity<Map<String, Object>> getSystemStats() {
        long totalCustomers = customerRepository.count();
        long activeCustomers = customerRepository.findAll().stream().filter(Customer::isActive).count();
        return ResponseEntity.ok(Map.of(
            "totalCustomers", totalCustomers,
            "activeCustomers", activeCustomers,
            "inactiveCustomers", totalCustomers - activeCustomers
        ));
    }

    @PostMapping("/customers")
    public ResponseEntity<?> createCustomer(@RequestBody Map<String, Object> payload) {
        try {
            String name = (String) payload.get("name");
            String email = (String) payload.get("email");
            String phone = (String) payload.getOrDefault("phone", "");
            String username = (String) payload.get("username");
            String password = (String) payload.get("password");
            String roleStr = (String) payload.getOrDefault("role", "CUSTOMER");
            String accountTypeStr = (String) payload.getOrDefault("accountType", "SAVINGS");
            BigDecimal initialBalance = payload.get("initialBalance") != null
                ? new BigDecimal(payload.get("initialBalance").toString())
                : BigDecimal.ZERO;

            Customer customer = Customer.builder()
                .name(name)
                .email(email)
                .phone(phone)
                .username(username)
                .password(password)
                .role(Customer.Role.valueOf(roleStr.toUpperCase()))
                .active(true)
                .build();

            Customer saved = authService.register(customer);
            Account account = null;
            if (saved.getRole() == Customer.Role.CUSTOMER) {
                account = accountService.createAccount(
                    String.valueOf(saved.getCustomerId()),
                    Account.AccountType.valueOf(accountTypeStr.toUpperCase()),
                    initialBalance
                );
            }
            saved.setPassword(null);
            return ResponseEntity.ok(Map.of(
                "customer", saved,
                "accountId", account != null ? account.getAccountId() : ""
            ));
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.badRequest().body(Map.of("message", ex.getMessage()));
        }
    }
}
