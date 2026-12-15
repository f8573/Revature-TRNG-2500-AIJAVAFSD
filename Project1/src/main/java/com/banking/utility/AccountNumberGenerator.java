package com.banking.utility;

import java.util.concurrent.ThreadLocalRandom;

/** Generates a 12-digit account number. The primary key remains the final uniqueness guard. */
public final class AccountNumberGenerator {
    private static final long MINIMUM = 100_000_000_000L;
    private static final long MAXIMUM_EXCLUSIVE = 1_000_000_000_000L;

    private AccountNumberGenerator() {
    }

    public static long generate() {
        return ThreadLocalRandom.current().nextLong(MINIMUM, MAXIMUM_EXCLUSIVE);
    }
}
