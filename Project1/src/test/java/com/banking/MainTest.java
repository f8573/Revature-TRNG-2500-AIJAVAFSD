package com.banking;

import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doThrow;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

import com.banking.database.TestJdbcDriver;
import com.banking.exception.BankingException;
import com.banking.model.Account;
import com.banking.model.AccountType;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.PrintStream;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.Map;
import java.util.Optional;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.junit.jupiter.api.Test;

class MainTest {
    @Test
    void dispatchesEveryMenuChoiceAndPrintsResults() throws Exception {
        BankOperations operations = mock(BankOperations.class);
        Customer customer = new Customer(1, "Ada Lovelace", "ada@example.com", "5550142");
        Account account = new Account(111L, 1, "Ada Lovelace", AccountType.SAVINGS,
                new BigDecimal("100.00"), LocalDate.of(2026, 12, 18));
        Transaction out = new Transaction(1, 111L, TransactionType.TRANSFER_OUT, new BigDecimal("5.00"),
                "TRF-out", LocalDateTime.of(2026, 12, 18, 10, 0));
        Transaction deposit = new Transaction(2, 111L, TransactionType.DEPOSIT, new BigDecimal("25.00"),
                "DEP-in", LocalDateTime.of(2026, 12, 18, 10, 1));
        Map<TransactionType, BigDecimal> summary = new EnumMap<>(TransactionType.class);
        summary.put(TransactionType.TRANSFER_OUT, new BigDecimal("5.00"));
        summary.put(TransactionType.DEPOSIT, new BigDecimal("25.00"));
        when(operations.createCustomer("Ada Lovelace", "ada@example.com", "5550142")).thenReturn(customer);
        when(operations.createAccount(1, AccountType.SAVINGS)).thenReturn(account);
        when(operations.findCustomerById(1)).thenReturn(Optional.of(customer));
        when(operations.findCustomerById(2)).thenReturn(Optional.empty());
        when(operations.getBalance(111L)).thenReturn(new BigDecimal("115.00"));
        when(operations.findAccountByNumber(111L)).thenReturn(Optional.of(account));
        when(operations.findAccountByNumber(999L)).thenReturn(Optional.empty());
        when(operations.getTransactionHistory(111L)).thenReturn(Arrays.asList(out, deposit));
        when(operations.getTransactionSummary(111L)).thenReturn(summary);
        when(operations.getTransactionHistory(222L)).thenReturn(Collections.<Transaction>emptyList());
        when(operations.getTransactionSummary(222L)).thenReturn(new EnumMap<>(TransactionType.class));

        String input = "0\n1\nAda Lovelace\nada@example.com\n555 0142\n2\n1\n1\n3\n1\n3\n2\n"
                + "4\n111\n25.00\n5\n111\n10.00\n6\n111\n6\n999\n"
                + "7\n111\n222\n5.00\n8\n111\n8\n222\n9\n";
        String output = runConsole(operations, input);

        assertTrue(output.contains("Choose a number from 1 through 9."));
        assertTrue(output.contains("Customer created."));
        assertTrue(output.contains("Account created with a zero balance."));
        assertTrue(output.contains("No customer has ID 2."));
        assertTrue(output.contains("Current balance: $115.00"));
        assertTrue(output.contains("Account 999 was not found."));
        assertTrue(output.contains("-5.00"));
        assertTrue(output.contains("No transactions have been recorded for this account."));
        assertTrue(output.contains("Goodbye."));
    }

    @Test
    void handlesBankingAndSqlErrorsAndEndOfInput() throws Exception {
        BankOperations operations = mock(BankOperations.class);
        when(operations.createCustomer("Ada Lovelace", "ada@example.com", "5550142"))
                .thenThrow(new BankingException("duplicate email"));
        doThrow(new SQLException("private database detail", "42000", 7))
                .when(operations).deposit(eq(111L), any(BigDecimal.class));
        String input = "1\nAda Lovelace\nada@example.com\n5550142\n4\n111\n1.00\n10\n";
        Logger logger = Logger.getLogger(Main.class.getName());
        Level priorLevel = logger.getLevel();
        logger.setLevel(Level.OFF);
        try {
            String output = runConsole(operations, input);
            assertTrue(output.contains("Operation not completed: duplicate email"));
            assertTrue(output.contains("Database operation failed. Please check the database and try again."));
            assertTrue(output.contains("Choose a number from 1 through 9."));
            assertTrue(output.contains("No more input was provided. Goodbye."));
            org.junit.jupiter.api.Assertions.assertFalse(output.contains("private database detail"));
        } finally {
            logger.setLevel(priorLevel);
        }
    }

    @Test
    void mainConnectsAndRunsTheConsole(@org.junit.jupiter.api.io.TempDir File directory) throws Exception {
        File config = new File(directory, "db.properties");
        Files.write(config.toPath(), "db.url=jdbc:coverage:main\ndb.user=test\ndb.password=test\n"
                .getBytes(StandardCharsets.UTF_8));
        String priorConfig = System.getProperty("banking.config");
        java.io.InputStream priorInput = System.in;
        PrintStream priorOutput = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        Connection connection = mock(Connection.class);
        TestJdbcDriver.connection = connection;
        TestJdbcDriver.register();
        try {
            System.setProperty("banking.config", config.getPath());
            System.setIn(new ByteArrayInputStream("9\n".getBytes(StandardCharsets.UTF_8)));
            System.setOut(new PrintStream(output, true, "UTF-8"));
            Main.main(new String[0]);
        } finally {
            System.setIn(priorInput);
            System.setOut(priorOutput);
            if (priorConfig == null) {
                System.clearProperty("banking.config");
            } else {
                System.setProperty("banking.config", priorConfig);
            }
            TestJdbcDriver.deregister();
        }
        String transcript = new String(output.toByteArray(), StandardCharsets.UTF_8);
        assertTrue(transcript.contains("Connected to the banking database."));
        assertTrue(transcript.contains("Goodbye."));
    }

    @Test
    void reportsConnectionFailureWithoutOpeningMenu() throws Exception {
        PrintStream priorError = System.err;
        ByteArrayOutputStream error = new ByteArrayOutputStream();
        Logger logger = Logger.getLogger(Main.class.getName());
        Level priorLevel = logger.getLevel();
        try {
            logger.setLevel(Level.OFF);
            System.setErr(new PrintStream(error, true, "UTF-8"));
            Main.launch(() -> {
                throw new SQLException("database is unavailable", "08001", 9);
            });
        } finally {
            System.setErr(priorError);
            logger.setLevel(priorLevel);
        }
        assertTrue(new String(error.toByteArray(), StandardCharsets.UTF_8)
                .contains("Cannot connect to MySQL."));
    }

    private static String runConsole(BankOperations operations, String input) throws Exception {
        PrintStream prior = System.out;
        ByteArrayOutputStream output = new ByteArrayOutputStream();
        try {
            System.setOut(new PrintStream(output, true, "UTF-8"));
            new Main(operations, new Scanner(input)).run();
        } finally {
            System.setOut(prior);
        }
        return new String(output.toByteArray(), StandardCharsets.UTF_8);
    }
}
