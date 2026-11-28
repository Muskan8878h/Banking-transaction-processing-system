package com.skybank.config;

import com.skybank.model.entity.Account;
import com.skybank.model.entity.Customer;
import com.skybank.repository.AccountRepository;
import com.skybank.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Component
@RequiredArgsConstructor
@Slf4j
public class DataInitializer implements CommandLineRunner {

    private final CustomerRepository customerRepository;
    private final AccountRepository accountRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(String... args) {
        if (!customerRepository.existsByUsername("admin")) {
            customerRepository.save(Customer.builder()
                .name("Suresh Admin")
                .email("admin@skybank.com")
                .phone("+919000000001")
                .username("admin")
                .password(passwordEncoder.encode("admin123"))
                .role(Customer.Role.ADMIN)
                .active(true)
                .build());
            log.info("Seeded default admin user (username=admin)");
        }

        Customer customer1 = customerRepository.findByUsername("customer1").orElse(null);
        if (customer1 == null) {
            customer1 = customerRepository.save(Customer.builder()
                .name("Aarav Sharma")
                .email("user@skybank.com")
                .phone("+919812345601")
                .username("customer1")
                .password(passwordEncoder.encode("password123"))
                .role(Customer.Role.CUSTOMER)
                .active(true)
                .build());
            log.info("Seeded default customer1 user");
        }

        Customer customer2 = customerRepository.findByUsername("customer2").orElse(null);
        if (customer2 == null) {
            customer2 = customerRepository.save(Customer.builder()
                .name("Priya Patel")
                .email("priya@skybank.com")
                .phone("+919812345602")
                .username("customer2")
                .password(passwordEncoder.encode("password123"))
                .role(Customer.Role.CUSTOMER)
                .active(true)
                .build());
            log.info("Seeded default customer2 user");
        }

        if (!accountRepository.existsById("ACC1001")) {
            accountRepository.save(Account.builder()
                .accountId("ACC1001")
                .customer(customer1)
                .accountType(Account.AccountType.SAVINGS)
                .balance(new BigDecimal("45000.00"))
                .status(Account.AccountStatus.ACTIVE)
                .build());
        }

        if (!accountRepository.existsById("ACC1002")) {
            accountRepository.save(Account.builder()
                .accountId("ACC1002")
                .customer(customer1)
                .accountType(Account.AccountType.CURRENT)
                .balance(new BigDecimal("82000.00"))
                .status(Account.AccountStatus.ACTIVE)
                .build());
        }

        if (!accountRepository.existsById("ACC1003")) {
            accountRepository.save(Account.builder()
                .accountId("ACC1003")
                .customer(customer2)
                .accountType(Account.AccountType.SAVINGS)
                .balance(new BigDecimal("23500.00"))
                .status(Account.AccountStatus.ACTIVE)
                .build());
        }
    }
}
