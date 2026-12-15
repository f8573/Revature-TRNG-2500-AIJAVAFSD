package com.banking.utility;

import java.util.UUID;

public final class TransactionReferenceGenerator {
    private TransactionReferenceGenerator() {
    }

    public static String generate(String prefix) {
        return prefix + "-" + UUID.randomUUID().toString();
    }
}
