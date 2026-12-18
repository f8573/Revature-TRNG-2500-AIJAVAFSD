package com.banking.model;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import org.junit.jupiter.api.Test;

class ModelTest {
    @Test
    void exposesCustomerFields() {
        Customer customer = new Customer(8, "Ada Lovelace", "ada@example.com", "5550142");

        assertEquals(8, customer.getCustomerId());
        assertEquals("Ada Lovelace", customer.getName());
        assertEquals("ada@example.com", customer.getEmail());
        assertEquals("5550142", customer.getPhone());
    }

    @Test
    void exposesAccountFields() {
        LocalDate created = LocalDate.of(2026, 12, 18);
        Account account = new Account(123456789012L, 8, "Ada Lovelace", AccountType.SAVINGS,
                new BigDecimal("25.50"), created);

        assertEquals(123456789012L, account.getAccountNumber());
        assertEquals(8, account.getCustomerId());
        assertEquals("Ada Lovelace", account.getCustomerName());
        assertEquals(AccountType.SAVINGS, account.getType());
        assertEquals(new BigDecimal("25.50"), account.getBalance());
        assertEquals(created, account.getCreatedDate());
    }

    @Test
    void exposesTransactionFields() {
        LocalDateTime recordedAt = LocalDateTime.of(2026, 12, 18, 10, 30);
        Transaction transaction = new Transaction(4, 123456789012L, TransactionType.TRANSFER_IN,
                new BigDecimal("12.75"), "TRF-demo", recordedAt);

        assertEquals(4, transaction.getTransactionId());
        assertEquals(123456789012L, transaction.getAccountNumber());
        assertEquals(TransactionType.TRANSFER_IN, transaction.getType());
        assertEquals(new BigDecimal("12.75"), transaction.getAmount());
        assertEquals("TRF-demo", transaction.getReference());
        assertEquals(recordedAt, transaction.getDateTime());
    }

    @Test
    void exposesAllSupportedEnumValues() {
        assertEquals(2, AccountType.values().length);
        assertEquals(AccountType.SAVINGS, AccountType.valueOf("SAVINGS"));
        assertEquals(AccountType.CURRENT, AccountType.valueOf("CURRENT"));
        assertEquals(4, TransactionType.values().length);
        assertEquals(TransactionType.DEPOSIT, TransactionType.valueOf("DEPOSIT"));
        assertEquals(TransactionType.WITHDRAWAL, TransactionType.valueOf("WITHDRAWAL"));
        assertEquals(TransactionType.TRANSFER_IN, TransactionType.valueOf("TRANSFER_IN"));
        assertEquals(TransactionType.TRANSFER_OUT, TransactionType.valueOf("TRANSFER_OUT"));
    }
}
