package com.skybank.service;

import com.skybank.model.dto.LoginRequest;
import com.skybank.model.dto.LoginResponse;
import com.skybank.model.entity.Customer;
import com.skybank.repository.CustomerRepository;
import com.skybank.security.JwtTokenProvider;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Slf4j
public class AuthService {

    private final AuthenticationManager authenticationManager;
    private final CustomerRepository customerRepository;
    private final JwtTokenProvider jwtTokenProvider;
    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public LoginResponse login(LoginRequest request) {
        Authentication auth = authenticationManager.authenticate(
            new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        UserDetails userDetails = (UserDetails) auth.getPrincipal();
        String token = jwtTokenProvider.generateToken(userDetails);

        Customer customer = customerRepository.findByUsername(userDetails.getUsername())
            .or(() -> customerRepository.findByEmail(request.getUsername()))
            .orElseThrow(() -> new UsernameNotFoundException("User not found"));

        log.info("User logged in: username={} role={}", customer.getUsername(), customer.getRole());

        return LoginResponse.builder()
            .token(token)
            .username(customer.getUsername())
            .role(customer.getRole().name())
            .customerId(customer.getCustomerId())
            .name(customer.getName())
            .expiresIn(jwtTokenProvider.getExpiration())
            .build();
    }

    @Transactional
    public Customer register(Customer customer) {
        if (customerRepository.existsByUsername(customer.getUsername())) {
            throw new IllegalArgumentException("Username already exists: " + customer.getUsername());
        }
        if (customerRepository.existsByEmail(customer.getEmail())) {
            throw new IllegalArgumentException("Email already exists: " + customer.getEmail());
        }
        customer.setPassword(passwordEncoder.encode(customer.getPassword()));
        if (customer.getRole() == null) {
            customer.setRole(Customer.Role.CUSTOMER);
        }
        Customer saved = customerRepository.save(customer);
        log.info("New customer registered: username={} role={}", saved.getUsername(), saved.getRole());
        return saved;
    }

    @Transactional
    public void changePassword(String username, String currentPassword, String newPassword) {
        Customer customer = customerRepository.findByUsername(username)
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        if (!passwordEncoder.matches(currentPassword, customer.getPassword())) {
            throw new IllegalArgumentException("Current password is incorrect");
        }
        if (newPassword == null || newPassword.length() < 8) {
            throw new IllegalArgumentException("New password must be at least 8 characters");
        }

        customer.setPassword(passwordEncoder.encode(newPassword));
        customerRepository.save(customer);
        log.info("Password changed for username={}", username);
    }
}
