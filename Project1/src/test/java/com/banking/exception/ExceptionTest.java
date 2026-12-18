package com.banking.exception;

import static org.junit.jupiter.api.Assertions.assertEquals;

import org.junit.jupiter.api.Test;

class ExceptionTest {
    @Test
    void preservesMessagesAcrossBankingExceptions() {
        assertEquals("base", new BankingException("base").getMessage());
        assertEquals("customer", new CustomerNotFoundException("customer").getMessage());
        assertEquals("balance", new InsufficientBalanceException("balance").getMessage());
        assertEquals("account", new InvalidAccountException("account").getMessage());
    }
}
