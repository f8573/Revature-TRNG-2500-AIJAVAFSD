package com.banking.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** One account-side record of a deposit, withdrawal, or transfer. */
public final class Transaction {
    private final long transactionId;
    private final long accountNumber;
    private final TransactionType type;
    private final BigDecimal amount;
    private final String reference;
    private final LocalDateTime dateTime;

    public Transaction(long transactionId, long accountNumber, TransactionType type,
                       BigDecimal amount, String reference, LocalDateTime dateTime) {
        this.transactionId = transactionId;
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.reference = reference;
        this.dateTime = dateTime;
    }

    public long getTransactionId() {
        return transactionId;
    }

    public long getAccountNumber() {
        return accountNumber;
    }

    public TransactionType getType() {
        return type;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getReference() {
        return reference;
    }

    public LocalDateTime getDateTime() {
        return dateTime;
    }
}
