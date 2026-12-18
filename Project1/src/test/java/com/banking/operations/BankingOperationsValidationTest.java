package com.banking.operations;

import static org.junit.jupiter.api.Assertions.assertThrows;

import com.banking.exception.BankingException;
import org.junit.jupiter.api.Test;

class BankingOperationsValidationTest {
    private final BankingOperations operations = new BankingOperations();

    @Test
    void rejectsUnsafeCustomerNameBeforeDatabaseAccess() {
        assertThrows(BankingException.class,
                () -> operations.createCustomer("Jane <script>", "jane@example.com", "5550142"));
    }

    @Test
    void rejectsMalformedEmailBeforeDatabaseAccess() {
        assertThrows(BankingException.class,
                () -> operations.createCustomer("Jane Doe", "not-an-email", "5550142"));
    }

    @Test
    void rejectsMalformedPhoneBeforeDatabaseAccess() {
        assertThrows(BankingException.class,
                () -> operations.createCustomer("Jane Doe", "jane@example.com", "555-ABC-0142"));
    }
}
