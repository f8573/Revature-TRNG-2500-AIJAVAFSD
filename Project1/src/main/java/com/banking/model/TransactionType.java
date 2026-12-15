package com.banking.model;

/** Transfer directions are separate so account history clearly shows incoming and outgoing funds. */
public enum TransactionType {
    DEPOSIT,
    WITHDRAWAL,
    TRANSFER_IN,
    TRANSFER_OUT
}
