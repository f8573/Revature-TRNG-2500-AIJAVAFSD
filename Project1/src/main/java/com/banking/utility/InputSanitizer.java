package com.banking.utility;

import java.math.BigDecimal;
import java.net.IDN;
import java.text.Normalizer;
import java.util.Locale;
import java.util.regex.Pattern;

/** Validates and canonicalizes all user-controlled customer and numeric input. */
public final class InputSanitizer {
    private static final Pattern NAME = Pattern.compile("^[\\p{L}\\p{M}]+(?:[ .'-][\\p{L}\\p{M}]+)*$");
    private static final Pattern EMAIL_LOCAL =
            Pattern.compile("^[a-z0-9!#$%&'*+/=?^_`{|}~-]+(?:\\.[a-z0-9!#$%&'*+/=?^_`{|}~-]+)*$");
    private static final Pattern DOMAIN_LABEL = Pattern.compile("(?i)^[a-z0-9](?:[a-z0-9-]{0,61}[a-z0-9])?$");
    private static final Pattern AMOUNT = Pattern.compile("^(?:0|[1-9][0-9]{0,9})(?:\\.[0-9]{1,2})?$");
    private static final Pattern PHONE = Pattern.compile("^\\+?[0-9(). -]+$");

    private InputSanitizer() {
    }

    public static String customerName(String raw, int maximumLength) {
        if (maximumLength < 1) {
            throw new IllegalArgumentException("Maximum name length must be positive.");
        }
        String value = normalize(raw, "Customer name");
        if (value.isEmpty()) {
            throw new IllegalArgumentException("Customer name is required.");
        }
        if (value.codePointCount(0, value.length()) > maximumLength) {
            throw new IllegalArgumentException("Customer name must not exceed " + maximumLength + " characters.");
        }
        if (!NAME.matcher(value).matches()) {
            throw new IllegalArgumentException("Use letters, spaces, apostrophes, periods, and hyphens in the name.");
        }
        return value;
    }

    public static String email(String raw) {
        String value = normalize(raw, "Email").toLowerCase(Locale.ROOT);
        if (value.length() > 100) {
            throw new IllegalArgumentException("Email must not exceed 100 characters.");
        }
        int at = value.indexOf('@');
        if (at <= 0 || at != value.lastIndexOf('@') || at > 64) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        String local = value.substring(0, at);
        String domain = value.substring(at + 1);
        if (!EMAIL_LOCAL.matcher(local).matches()) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        if (domain.isEmpty()) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        final String asciiDomain;
        try {
            asciiDomain = IDN.toASCII(domain).toLowerCase(Locale.ROOT);
        } catch (IllegalArgumentException ex) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        if (asciiDomain.length() > 253 || asciiDomain.indexOf('.') < 1) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        String[] labels = asciiDomain.split("\\.", -1);
        for (String label : labels) {
            // IDN.toASCII enforces the 63-character DNS label limit; this checks the ASCII label syntax.
            if (!DOMAIN_LABEL.matcher(label).matches()) {
                throw new IllegalArgumentException("Enter a valid email address.");
            }
        }
        String topLevelDomain = labels[labels.length - 1];
        // DOMAIN_LABEL already guarantees that the last character is alphanumeric.
        if (topLevelDomain.length() < 2 || !Character.isLetter(topLevelDomain.charAt(0))) {
            throw new IllegalArgumentException("Enter a valid email address.");
        }
        String canonical = local + "@" + asciiDomain;
        if (canonical.length() > 100) {
            throw new IllegalArgumentException("Email must not exceed 100 characters.");
        }
        return canonical;
    }

    public static String phone(String raw) {
        String value = normalize(raw, "Phone");
        if (value.length() > 32 || !PHONE.matcher(value).matches()) {
            throw new IllegalArgumentException("Enter a phone number with 7 to 15 digits.");
        }
        int open = value.indexOf('(');
        int close = value.indexOf(')');
        if ((open == -1) != (close == -1) || (open >= 0 && (close < open || value.indexOf('(', open + 1) >= 0
                || value.indexOf(')', close + 1) >= 0 || value.substring(open + 1, close).replaceAll("[^0-9]", "").isEmpty()))) {
            throw new IllegalArgumentException("Enter a phone number with 7 to 15 digits.");
        }
        String digits = value.replaceAll("[^0-9]", "");
        if (digits.length() < 7 || digits.length() > 15) {
            throw new IllegalArgumentException("Enter a phone number with 7 to 15 digits.");
        }
        return digits;
    }

    public static int integer(String raw) {
        String value = normalize(raw, "Number");
        if (value.length() > 10 || !value.matches("^[0-9]+$")) {
            throw new IllegalArgumentException("Enter a whole number using digits only.");
        }
        try {
            return Integer.parseInt(value);
        } catch (NumberFormatException ex) {
            throw new IllegalArgumentException("Enter a valid whole number.");
        }
    }

    public static long positiveLong(String raw) {
        String value = normalize(raw, "Account number");
        if (value.length() > 19 || !value.matches("^[0-9]+$")) {
            throw new IllegalArgumentException("Enter a valid number greater than zero.");
        }
        try {
            long parsed = Long.parseLong(value);
            if (parsed > 0) {
                return parsed;
            }
        } catch (NumberFormatException ignored) {
            // Use the same message for overflow, malformed, and non-positive input.
        }
        throw new IllegalArgumentException("Enter a valid number greater than zero.");
    }

    public static BigDecimal positiveAmount(String raw) {
        String value = normalize(raw, "Amount");
        if (!AMOUNT.matcher(value).matches()) {
            throw new IllegalArgumentException("Enter a positive amount with at most two decimal places.");
        }
        BigDecimal amount = new BigDecimal(value);
        // The strict AMOUNT pattern already caps the value at DECIMAL(12,2)'s maximum.
        if (amount.signum() <= 0) {
            throw new IllegalArgumentException("Enter a positive amount up to 9999999999.99.");
        }
        return amount.setScale(2);
    }

    private static String normalize(String raw, String field) {
        if (raw == null) {
            throw new IllegalArgumentException(field + " is required.");
        }
        for (int offset = 0; offset < raw.length();) {
            int codePoint = raw.codePointAt(offset);
            int kind = Character.getType(codePoint);
            if (Character.isISOControl(codePoint) || kind == Character.FORMAT || kind == Character.PRIVATE_USE
                    || kind == Character.SURROGATE || kind == Character.UNASSIGNED) {
                throw new IllegalArgumentException(field + " contains unsupported characters.");
            }
            offset += Character.charCount(codePoint);
        }
        String normalized = Normalizer.normalize(raw, Normalizer.Form.NFKC);
        return normalized.replaceAll("[\\p{Z}\\s]+", " ").trim();
    }
}
