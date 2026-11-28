package com.skybank;

import com.skybank.model.dto.LoginRequest;
import com.skybank.model.dto.LoginResponse;
import com.skybank.model.entity.Customer;
import com.skybank.repository.CustomerRepository;
import com.skybank.security.JwtTokenProvider;
import com.skybank.service.AuthService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock private AuthenticationManager authenticationManager;
    @Mock private UserDetailsService userDetailsService;
    @Mock private JwtTokenProvider jwtTokenProvider;
    @Mock private CustomerRepository customerRepository;

    @InjectMocks
    private AuthService authService;

    private Customer testCustomer;
    private UserDetails userDetails;

    @BeforeEach
    void setUp() {
        testCustomer = Customer.builder()
            .customerId(1L)
            .username("john.doe")
            .name("John Doe")
            .email("john@skybank.com")
            .role(Customer.Role.CUSTOMER)
            .active(true)
            .build();

        userDetails = User.builder()
            .username("john.doe")
            .password("hashed")
            .authorities(List.of())
            .build();
    }

    @Test
    void login_Success_ReturnsToken() {
        // Arrange
        LoginRequest request = LoginRequest.builder()
            .username("john.doe")
            .password("password123")
            .build();

        org.springframework.security.core.Authentication mockAuth =
            mock(org.springframework.security.core.Authentication.class);
        when(mockAuth.getPrincipal()).thenReturn(userDetails);
        when(authenticationManager.authenticate(any(UsernamePasswordAuthenticationToken.class)))
            .thenReturn(mockAuth);
        when(jwtTokenProvider.generateToken(userDetails)).thenReturn("mock-jwt-token");
        when(jwtTokenProvider.getExpiration()).thenReturn(86400000L);
        when(customerRepository.findByUsername("john.doe")).thenReturn(Optional.of(testCustomer));

        // Act
        LoginResponse response = authService.login(request);

        // Assert
        assertNotNull(response);
        assertEquals("mock-jwt-token", response.getToken());
        assertEquals("john.doe", response.getUsername());
        assertEquals("CUSTOMER", response.getRole());
        assertEquals(1L, response.getCustomerId());
        assertEquals("John Doe", response.getName());
        assertEquals(86400000L, response.getExpiresIn());

        verify(authenticationManager).authenticate(any());
        verify(customerRepository).findByUsername("john.doe");
    }

    @Test
    void login_InvalidCredentials_ThrowsException() {
        LoginRequest request = LoginRequest.builder()
            .username("bad.user")
            .password("wrong")
            .build();

        when(authenticationManager.authenticate(any()))
            .thenThrow(new org.springframework.security.authentication.BadCredentialsException("Bad credentials"));

        assertThrows(org.springframework.security.authentication.BadCredentialsException.class,
            () -> authService.login(request));

        verify(customerRepository, never()).findByUsername(any());
    }
}
