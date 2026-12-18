package com.banking.utility;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.math.BigDecimal;
import java.util.Collections;
import org.junit.jupiter.api.Test;

class InputSanitizerTest {
    private static String repeated(String value, int count) {
        StringBuilder result = new StringBuilder(count);
        for (int index = 0; index < count; index++) {
            result.append(value);
        }
        return result.toString();
    }

    @Test
    void normalizesAndValidatesCustomerNames() {
        assertEquals("Anne Marie", InputSanitizer.customerName("  Ａｎｎｅ　 Marie  ", 100));
        assertEquals("O'Connor", InputSanitizer.customerName("O'Connor", 100));
        assertEquals("Anne-Marie", InputSanitizer.customerName("Anne-Marie", 100));

        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.customerName(null, 100));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.customerName("   ", 100));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.customerName(repeated("A", 101), 100));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.customerName("Jane <script>", 100));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.customerName("Jane\u200B Doe", 100));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.customerName("Jane\nDoe", 100));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.customerName("Jane\uE000Doe", 100));
        assertThrows(IllegalArgumentException.class,
                () -> InputSanitizer.customerName("Jane" + String.valueOf((char) 0xD800) + "Doe", 100));
        assertThrows(IllegalArgumentException.class,
                () -> InputSanitizer.customerName("Jane" + new String(Character.toChars(0x0378)) + "Doe", 100));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.customerName("Jane", 0));
    }

    @Test
    void canonicalizesAndValidatesEmails() {
        assertEquals("jane.doe+demo@example.com", InputSanitizer.email(" Jane.Doe+Demo@EXAMPLE.COM "));
        assertEquals("user@xn--bcher-kva.de", InputSanitizer.email("User@bücher.de"));

        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.email(null));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.email("not-an-email"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.email("a..b@example.com"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.email("a@@example.com"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.email("a@"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.email("bad local@example.com"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.email("a@localhost"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.email("a@.example.com"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.email("a@-bad.example.com"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.email("a@bad..example.com"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.email("a@bad_domain.example.com"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.email("a@example.a"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.email("a@example.123"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.email("a\n@example.com"));
        String expandedDomain = String.join(".", Collections.nCopies(15, "é")) + ".com";
        assertThrows(IllegalArgumentException.class,
                () -> InputSanitizer.email("a@" + expandedDomain));
        String overlongAsciiDomain = String.join(".", Collections.nCopies(32, "\u00E9")) + ".com";
        assertThrows(IllegalArgumentException.class,
                () -> InputSanitizer.email("a@" + overlongAsciiDomain));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.email(repeated("a", 65) + "@example.com"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.email(repeated("a", 95) + "@example.com"));
    }

    @Test
    void canonicalizesAndValidatesPhoneNumbers() {
        assertEquals("15550141234", InputSanitizer.phone("+1 (555) 014-1234"));
        assertEquals("5550142", InputSanitizer.phone("555.0142"));

        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.phone(null));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.phone("555-ABC-0142"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.phone("(555 014-1234"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.phone("555) 014-1234"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.phone(") (5550142"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.phone("((555)) 014-1234"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.phone("(555)) 014-1234"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.phone("(-) 555-0142"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.phone("555-014"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.phone(repeated("1", 16)));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.phone(repeated("1", 33)));
    }

    @Test
    void acceptsOnlyBoundedWholeNumbers() {
        assertEquals(9, InputSanitizer.integer(" 9 "));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.integer(null));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.integer("-1"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.integer("1.0"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.integer("2147483648"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.integer("12345678901"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.integer("\u202e1"));
    }

    @Test
    void acceptsOnlyPositiveLongIdentifiers() {
        assertEquals(123456789012L, InputSanitizer.positiveLong(" 123456789012 "));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.positiveLong(null));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.positiveLong("0"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.positiveLong("-1"));
        assertThrows(IllegalArgumentException.class,
                () -> InputSanitizer.positiveLong("9999999999999999999"));
        assertThrows(IllegalArgumentException.class,
                () -> InputSanitizer.positiveLong("12345678901234567890"));
    }

    @Test
    void acceptsOnlyPositiveDecimalAmountsWithinDatabasePrecision() {
        assertEquals(new BigDecimal("12.50"), InputSanitizer.positiveAmount(" 12.5 "));
        assertEquals(new BigDecimal("9999999999.99"), InputSanitizer.positiveAmount("9999999999.99"));

        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.positiveAmount(null));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.positiveAmount("0"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.positiveAmount("-1.00"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.positiveAmount("1,000"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.positiveAmount("1e3"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.positiveAmount("1.234"));
        assertThrows(IllegalArgumentException.class, () -> InputSanitizer.positiveAmount("10000000000"));
    }
}
