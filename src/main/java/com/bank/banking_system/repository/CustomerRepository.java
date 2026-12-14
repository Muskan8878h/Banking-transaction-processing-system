
package com.bank.banking_system.repository;

import com.bank.banking_system.entity.Customer;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface CustomerRepository extends JpaRepository<Customer, Long> {

    // Finds a customer by their email address.
    Optional<Customer> findByEmail(String email);

    // Finds a customer by their phone number.
    Optional<Customer> findByPhone(String phone);

    // Checks whether an email address is already registered.
    boolean existsByEmail(String email);

    // Checks whether a phone number is already registered.
    boolean existsByPhone(String phone);
}
