
package com.bank.banking_system.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "users")
public class User {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "user_id")
    private Long id;

    @Column(name = "username", nullable = false, unique = true, length = 50)
    private String username;

    @Column(name = "password", nullable = false, length = 255)
    private String password;

    @Enumerated(EnumType.STRING)
    @Column(name = "role", nullable = false)
    private Role role;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", unique = true)
    private Customer customer;

    @Column(name = "is_active")
    private Boolean isActive = true;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    public enum Role {
        ADMIN,
        CUSTOMER
    }

    // Creates an empty user entity for persistence.
    public User() {
    }

    // Returns this user's database ID.
    public Long getId() {
        return id;
    }

    // Sets this user's database ID.
    public void setId(Long id) {
        this.id = id;
    }

    // Returns this user's login name.
    public String getUsername() {
        return username;
    }

    // Sets this user's login name.
    public void setUsername(String username) {
        this.username = username;
    }

    // Returns this user's encoded password.
    public String getPassword() {
        return password;
    }

    // Sets this user's encoded password.
    public void setPassword(String password) {
        this.password = password;
    }

    // Returns this user's access role.
    public Role getRole() {
        return role;
    }

    // Sets this user's access role.
    public void setRole(Role role) {
        this.role = role;
    }

    // Returns the customer linked to this user.
    public Customer getCustomer() {
        return customer;
    }

    // Links this user to a customer.
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    // Returns whether this user account is active.
    public Boolean getIsActive() {
        return isActive;
    }

    // Updates whether this user account is active.
    public void setIsActive(Boolean active) {
        isActive = active;
    }

    // Returns when this user record was created.
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Sets the user record's creation time.
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
