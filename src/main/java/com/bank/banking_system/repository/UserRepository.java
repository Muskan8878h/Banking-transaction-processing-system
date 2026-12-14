
package com.bank.banking_system.repository;

import com.bank.banking_system.entity.User;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.EntityGraph;

import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    // Finds a user by their login name.
    Optional<User> findByUsername(String username);

    // Checks whether a login name is already registered.
    boolean existsByUsername(String username);

    @EntityGraph(attributePaths = {"customer"})
    // Finds a user by login name and loads their customer.
    Optional<User> findWithCustomerByUsername(String username);
}
