package com.banking.utility;

import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class GeneratorTest {
    @Test
    void createsTwelveDigitAccountNumbers() {
        long accountNumber = AccountNumberGenerator.generate();

        assertTrue(accountNumber >= 100_000_000_000L);
        assertTrue(accountNumber < 1_000_000_000_000L);
    }

    @Test
    void createsReferencesWithTheRequestedPrefixAndUuid() {
        String reference = TransactionReferenceGenerator.generate("TRF");

        assertTrue(reference.matches("^TRF-[0-9a-f]{8}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{4}-[0-9a-f]{12}$"));
    }
}
