
package com.bank.banking_system.entity;

import jakarta.persistence.*;
import java.time.LocalDateTime;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
@Entity
@Table(name = "customers")
public class Customer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "customer_id")
    private Long id;

    @Column(name = "full_name", nullable = false, length = 100)
    private String fullName;

    @Column(name = "email", nullable = false, unique = true, length = 100)
    private String email;

    @Column(name = "phone", nullable = false, unique = true, length = 15)
    private String phone;

    @Column(name = "address", length = 255)
    private String address;

    @Column(name = "created_at", insertable = false, updatable = false)
    private LocalDateTime createdAt;

    // Creates an empty customer entity for persistence.
    public Customer() {
    }

    // Returns this customer's database ID.
    public Long getId() {
        return id;
    }

    // Sets this customer's database ID.
    public void setId(Long id) {
        this.id = id;
    }

    // Returns this customer's full name.
    public String getFullName() {
        return fullName;
    }

    // Updates this customer's full name.
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    // Returns this customer's email address.
    public String getEmail() {
        return email;
    }

    // Updates this customer's email address.
    public void setEmail(String email) {
        this.email = email;
    }

    // Returns this customer's phone number.
    public String getPhone() {
        return phone;
    }

    // Updates this customer's phone number.
    public void setPhone(String phone) {
        this.phone = phone;
    }

    // Returns this customer's address.
    public String getAddress() {
        return address;
    }

    // Updates this customer's address.
    public void setAddress(String address) {
        this.address = address;
    }

    // Returns when this customer record was created.
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Sets the customer record's creation time.
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
