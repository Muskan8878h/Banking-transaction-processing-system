
package com.bank.banking_system.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "accounts")
public class Account {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "account_id")
    private Long accountId;

    @Column(name = "account_number")
    private String accountNumber;

    // Many accounts can belong to one customer
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "customer_id", nullable = false)
    private Customer customer;

    @Column(name = "account_type")
    private String accountType;

    @Column(name = "balance")
    private BigDecimal balance;

    @Column(name = "status")
    private String status;

    // Returns this account's database ID.
    public Long getAccountId() {
        return accountId;
    }

    // Returns this account's account number.
    public String getAccountNumber() {
        return accountNumber;
    }

    // Returns the linked customer's ID when available.
    public Long getCustomerId() {
        return customer != null ? customer.getId() : null;
    }

    // Returns the customer who owns this account.
    public Customer getCustomer() {
        return customer;
    }

    // Returns this account's type.
    public String getAccountType() {
        return accountType;
    }

    // Returns this account's current balance.
    public BigDecimal getBalance() {
        return balance;
    }

    // Returns this account's current status.
    public String getStatus() {
        return status;
    }

    // Links this account to its customer.
    public void setCustomer(Customer customer) {
        this.customer = customer;
    }

    // Updates this account's balance.
    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }

    // Sets this account's account number.
    public void setAccountNumber(String accountNumber) {
        this.accountNumber = accountNumber;
    }

    // Sets this account's type.
    public void setAccountType(String accountType) {
        this.accountType = accountType;
    }

    // Updates this account's status.
    public void setStatus(String status) {
        this.status = status;
    }
}
