package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDate;

/** Account record. Savings and Current accounts share the supplied business rules. */
public final class Account {
    private final long accountNumber;
    private final int customerId;
    private final String customerName;
    private final AccountType type;
    private final BigDecimal balance;
    private final LocalDate createdDate;

    public Account(long accountNumber, int customerId, String customerName, AccountType type,
                   BigDecimal balance, LocalDate createdDate) {
        this.accountNumber = accountNumber;
        this.customerId = customerId;
        this.customerName = customerName;
        this.type = type;
        this.balance = balance;
        this.createdDate = createdDate;
    }

    public long getAccountNumber() {
        return accountNumber;
    }

    public int getCustomerId() {
        return customerId;
    }

    public String getCustomerName() {
        return customerName;
    }

    public AccountType getType() {
        return type;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }
}
