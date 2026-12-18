package com.banking.utility;

import com.banking.model.AccountType;

import java.math.BigDecimal;
import java.util.Scanner;

/** Repeats prompts until values pass the same canonical validation used by banking operations. */
public final class InputUtility {
    private final Scanner scanner;

    public InputUtility(Scanner scanner) {
        if (scanner == null) {
            throw new IllegalArgumentException("Scanner is required.");
        }
        this.scanner = scanner;
    }

    public int readInt(String prompt) {
        while (true) {
            try {
                return InputSanitizer.integer(readLine(prompt));
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    public int readPositiveInt(String prompt) {
        while (true) {
            int value = readInt(prompt);
            if (value > 0) {
                return value;
            }
            System.out.println("Enter a number greater than zero.");
        }
    }

    public long readPositiveLong(String prompt) {
        while (true) {
            try {
                return InputSanitizer.positiveLong(readLine(prompt));
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    public String readRequiredText(String prompt, int maximumLength) {
        while (true) {
            try {
                return InputSanitizer.customerName(readLine(prompt), maximumLength);
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    public String readEmail(String prompt) {
        while (true) {
            try {
                return InputSanitizer.email(readLine(prompt));
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    public String readPhone(String prompt) {
        while (true) {
            try {
                return InputSanitizer.phone(readLine(prompt));
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    public BigDecimal readPositiveAmount(String prompt) {
        while (true) {
            try {
                return InputSanitizer.positiveAmount(readLine(prompt));
            } catch (IllegalArgumentException ex) {
                System.out.println(ex.getMessage());
            }
        }
    }

    public AccountType readAccountType() {
        while (true) {
            System.out.println("Account type: 1. Savings  2. Current");
            String value = readLine("Choose account type: ").trim();
            if ("1".equals(value)) {
                return AccountType.SAVINGS;
            }
            if ("2".equals(value)) {
                return AccountType.CURRENT;
            }
            System.out.println("Choose 1 for Savings or 2 for Current.");
        }
    }

    private String readLine(String prompt) {
        System.out.print(prompt);
        if (!scanner.hasNextLine()) {
            throw new java.util.NoSuchElementException("End of input");
        }
        return scanner.nextLine();
    }
}
