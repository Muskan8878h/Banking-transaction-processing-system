package com.skybank.security;

import com.skybank.model.entity.Customer;
import com.skybank.repository.CustomerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class UserDetailsServiceImpl implements UserDetailsService {

    private final CustomerRepository customerRepository;

    @Override
    @Transactional(readOnly = true)
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        Customer customer = customerRepository.findByUsername(username)
            .or(() -> customerRepository.findByEmail(username))
            .orElseThrow(() -> new UsernameNotFoundException("User not found: " + username));

        if (!customer.isActive()) {
            throw new UsernameNotFoundException("User account is disabled: " + username);
        }

        return User.builder()
            .username(customer.getUsername())
            .password(customer.getPassword())
            .authorities(List.of(new SimpleGrantedAuthority("ROLE_" + customer.getRole().name())))
            .build();
    }
}
