package com.banking.utility;

import com.banking.model.AccountType;

import java.math.BigDecimal;
import java.util.Locale;
import java.util.Scanner;
import java.util.regex.Pattern;

/** Repeats prompts for malformed input instead of allowing parsing errors to end the program. */
public final class InputUtility {
    private static final BigDecimal MAXIMUM_AMOUNT = new BigDecimal("9999999999.99");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[^\\s@]+@[^\\s@]+\\.[^\\s@]+$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^[+()0-9 .-]{7,20}$");

    private final Scanner scanner;

    public InputUtility(Scanner scanner) {
        this.scanner = scanner;
    }

    public int readInt(String prompt) {
        while (true) {
            String value = readLine(prompt);
            try {
                return Integer.parseInt(value);
            } catch (NumberFormatException ex) {
                System.out.println("Enter a whole number.");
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
            String value = readLine(prompt);
            try {
                long parsed = Long.parseLong(value);
                if (parsed > 0) {
                    return parsed;
                }
            } catch (NumberFormatException ignored) {
                // The common validation message below covers malformed and non-positive values.
            }
            System.out.println("Enter a valid number greater than zero.");
        }
    }

    public String readRequiredText(String prompt, int maximumLength) {
        while (true) {
            String value = readLine(prompt);
            if (!value.isEmpty() && value.length() <= maximumLength) {
                return value;
            }
            System.out.println("Enter between 1 and " + maximumLength + " characters.");
        }
    }

    public String readEmail(String prompt) {
        while (true) {
            String email = readLine(prompt).toLowerCase(Locale.ROOT);
            if (email.length() <= 100 && EMAIL_PATTERN.matcher(email).matches()) {
                return email;
            }
            System.out.println("Enter a valid email address (maximum 100 characters).");
        }
    }

    public String readPhone(String prompt) {
        while (true) {
            String phone = readLine(prompt);
            int digits = phone.replaceAll("\\D", "").length();
            if (phone.length() <= 15 && digits >= 7 && digits <= 15
                    && PHONE_PATTERN.matcher(phone).matches()) {
                return phone;
            }
            System.out.println("Enter a phone number with 7 to 15 digits.");
        }
    }

    public BigDecimal readPositiveAmount(String prompt) {
        while (true) {
            String value = readLine(prompt);
            try {
                BigDecimal amount = new BigDecimal(value);
                if (amount.signum() > 0 && amount.scale() <= 2 && amount.compareTo(MAXIMUM_AMOUNT) <= 0) {
                    return amount.setScale(2);
                }
            } catch (NumberFormatException ignored) {
                // The common validation message below covers malformed and out-of-range values.
            }
            System.out.println("Enter an amount greater than zero, with no more than two decimal places.");
        }
    }

    public AccountType readAccountType() {
        while (true) {
            System.out.println("Account type: 1. Savings  2. Current");
            String value = readLine("Choose account type: ");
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
        return scanner.nextLine().trim();
    }
}
