package com.banking.utility;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.NoSuchElementException;
import java.util.Scanner;
import org.junit.jupiter.api.Test;

class InputUtilityTest {
    @Test
    void repromptsForEveryConsoleInputTypeAndAcceptsBothAccountKinds() {
        String input = String.join("\n", "letters", "9", "0", "2", "-1", "44", "<script>",
                "Ada Lovelace", "bad", "ada@example.com", "555-ABC", "5550142", "1e3", "3.75", "x", "1", "2");
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;
        try {
            System.setOut(new PrintStream(output, true, "UTF-8"));
            InputUtility utility = new InputUtility(new Scanner(input));
            assertEquals(9, utility.readInt("Number: "));
            assertEquals(2, utility.readPositiveInt("Positive: "));
            assertEquals(44L, utility.readPositiveLong("Long: "));
            assertEquals("Ada Lovelace", utility.readRequiredText("Name: ", 100));
            assertEquals("ada@example.com", utility.readEmail("Email: "));
            assertEquals("5550142", utility.readPhone("Phone: "));
            assertEquals(new java.math.BigDecimal("3.75"), utility.readPositiveAmount("Amount: "));
            assertEquals(com.banking.model.AccountType.SAVINGS, utility.readAccountType());
            assertEquals(com.banking.model.AccountType.CURRENT, utility.readAccountType());
        } catch (java.io.UnsupportedEncodingException ex) {
            throw new AssertionError(ex);
        } finally {
            System.setOut(original);
        }
        String transcript = new String(output.toByteArray(), StandardCharsets.UTF_8);
        org.junit.jupiter.api.Assertions.assertTrue(transcript.contains("whole number using digits only"));
        org.junit.jupiter.api.Assertions.assertTrue(transcript.contains("greater than zero"));
        org.junit.jupiter.api.Assertions.assertTrue(transcript.contains("Use letters"));
        org.junit.jupiter.api.Assertions.assertTrue(transcript.contains("Choose 1 for Savings or 2 for Current."));
    }

    @Test
    void repromptsUntilNameAndAmountAreValid() {
        String input = "<script>\nJane Doe\n1e3\n12.50\n";
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;
        try {
            System.setOut(new PrintStream(output, true, "UTF-8"));
            InputUtility utility = new InputUtility(new Scanner(input));
            assertEquals("Jane Doe", utility.readRequiredText("Name: ", 100));
            assertEquals(new java.math.BigDecimal("12.50"), utility.readPositiveAmount("Amount: "));
        } catch (java.io.UnsupportedEncodingException ex) {
            throw new AssertionError(ex);
        } finally {
            System.setOut(original);
        }
        String transcript = new String(output.toByteArray(), StandardCharsets.UTF_8);
        org.junit.jupiter.api.Assertions.assertTrue(transcript.contains("Use letters"));
        org.junit.jupiter.api.Assertions.assertTrue(transcript.contains("at most two decimal places"));
    }

    @Test
    void refusesToInventInputAtEndOfStream() {
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        PrintStream original = System.out;
        try {
            System.setOut(new PrintStream(output, true, "UTF-8"));
            InputUtility utility = new InputUtility(new Scanner(""));
            assertThrows(NoSuchElementException.class, () -> utility.readEmail("Email: "));
            assertThrows(IllegalArgumentException.class, () -> new InputUtility(null));
        } catch (java.io.UnsupportedEncodingException ex) {
            throw new AssertionError(ex);
        } finally {
            System.setOut(original);
        }
    }
}
