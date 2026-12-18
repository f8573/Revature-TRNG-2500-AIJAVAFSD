package com.banking.operations;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.doThrow;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.banking.exception.BankingException;
import com.banking.exception.CustomerNotFoundException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.AccountType;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import org.mockito.ArgumentCaptor;
import org.junit.jupiter.api.Test;

class BankingOperationsTest {
    private static final long ACCOUNT_A = 111L;
    private static final long ACCOUNT_B = 222L;
    private static final BigDecimal TEN = new BigDecimal("10.00");

    @Test
    void createsCustomerWithCanonicalValuesAndGeneratedId() throws Exception {
        ResultSet keys = mock(ResultSet.class);
        when(keys.next()).thenReturn(true);
        when(keys.getInt(1)).thenReturn(12);
        PreparedStatement insert = JdbcTestSupport.statement(null, 1);
        when(insert.getGeneratedKeys()).thenReturn(keys);
        Connection connection = JdbcTestSupport.connection(JdbcTestSupport.sequence(insert));

        Customer customer = service(connection).createCustomer(" Ada Lovelace ", "ADA@EXAMPLE.COM", "+1 (555) 014-1234");

        assertEquals(12, customer.getCustomerId());
        assertEquals("Ada Lovelace", customer.getName());
        assertEquals("ada@example.com", customer.getEmail());
        assertEquals("15550141234", customer.getPhone());
        verify(insert).setString(1, "Ada Lovelace");
        verify(insert).setString(2, "ada@example.com");
        verify(insert).setString(3, "15550141234");
    }

    @Test
    void handlesMissingCustomerKeyAndDuplicateEmail() throws Exception {
        ResultSet noKeys = mock(ResultSet.class);
        when(noKeys.next()).thenReturn(false);
        PreparedStatement missingKeyInsert = JdbcTestSupport.statement(null, 1);
        when(missingKeyInsert.getGeneratedKeys()).thenReturn(noKeys);
        BankingOperations missingKeyService = service(
                JdbcTestSupport.connection(JdbcTestSupport.sequence(missingKeyInsert)));
        assertThrows(SQLException.class,
                () -> missingKeyService.createCustomer("Ada", "ada@example.com", "5550142"));

        PreparedStatement duplicateInsert = JdbcTestSupport.statement(null, 0);
        when(duplicateInsert.executeUpdate()).thenThrow(new SQLIntegrityConstraintViolationException("duplicate"));
        BankingOperations duplicateService = service(
                JdbcTestSupport.connection(JdbcTestSupport.sequence(duplicateInsert)));
        assertThrows(BankingException.class,
                () -> duplicateService.createCustomer("Ada", "ada@example.com", "5550142"));
    }

    @Test
    void findsCustomersOrReturnsEmpty() throws Exception {
        ResultSet found = JdbcTestSupport.rows(JdbcTestSupport.row(
                "customer_id", 12, "customer_name", "Ada", "email", "ada@example.com", "phone", "5550142"));
        ResultSet missing = JdbcTestSupport.rows();
        BankingOperations operations = service(JdbcTestSupport.connection(JdbcTestSupport.sequence(
                JdbcTestSupport.statement(found, 0), JdbcTestSupport.statement(missing, 0))));

        Optional<Customer> result = operations.findCustomerById(12);
        Optional<Customer> absent = operations.findCustomerById(99);

        assertEquals("Ada", result.get().getName());
        assertFalse(absent.isPresent());
    }

    @Test
    void propagatesResourceCloseFailuresFromCustomerLookup() throws Exception {
        ResultSet resultSetFailure = JdbcTestSupport.rows();
        doThrow(new SQLException("result close failed")).when(resultSetFailure).close();
        Connection resultSetConnection = JdbcTestSupport.connection(JdbcTestSupport.sequence(
                JdbcTestSupport.statement(resultSetFailure, 0)));
        assertThrows(SQLException.class, () -> service(resultSetConnection).findCustomerById(1));

        PreparedStatement statementFailure = JdbcTestSupport.statement(JdbcTestSupport.rows(), 0);
        doThrow(new SQLException("statement close failed")).when(statementFailure).close();
        Connection statementConnection = JdbcTestSupport.connection(JdbcTestSupport.sequence(statementFailure));
        assertThrows(SQLException.class, () -> service(statementConnection).findCustomerById(1));

        Connection connectionFailure = JdbcTestSupport.connection(JdbcTestSupport.sequence(
                JdbcTestSupport.statement(JdbcTestSupport.rows(), 0)));
        doThrow(new SQLException("connection close failed")).when(connectionFailure).close();
        assertThrows(SQLException.class, () -> service(connectionFailure).findCustomerById(1));
    }

    @Test
    void suppressesCloseFailuresWhenCustomerLookupAlreadyFailed() throws Exception {
        ResultSet resultFailure = mock(ResultSet.class);
        when(resultFailure.next()).thenThrow(new SQLException("query failed"));
        doThrow(new SQLException("result close failed")).when(resultFailure).close();
        PreparedStatement statementFailure = mock(PreparedStatement.class);
        when(statementFailure.executeQuery()).thenReturn(resultFailure);
        doThrow(new SQLException("statement close failed")).when(statementFailure).close();
        Connection connectionFailure = JdbcTestSupport.connection(JdbcTestSupport.sequence(statementFailure));
        doThrow(new SQLException("connection close failed")).when(connectionFailure).close();

        SQLException failure = assertThrows(SQLException.class,
                () -> service(connectionFailure).findCustomerById(1));

        assertEquals(3, failure.getSuppressed().length);
    }

    @Test
    void handlesNullJdbcResourcesDuringCustomerLookup() throws Exception {
        assertThrows(NullPointerException.class, () -> service(null).findCustomerById(1));
        Connection noStatement = JdbcTestSupport.connection(sql -> null);
        assertThrows(NullPointerException.class, () -> service(noStatement).findCustomerById(1));
        Connection noResultSet = JdbcTestSupport.connection(JdbcTestSupport.sequence(mock(PreparedStatement.class)));
        assertThrows(NullPointerException.class, () -> service(noResultSet).findCustomerById(1));
    }

    @Test
    void createsAccountsAfterFindingTheOwner() throws Exception {
        assertThrows(BankingException.class, () -> new BankingOperations().createAccount(0, AccountType.SAVINGS));
        assertThrows(BankingException.class, () -> new BankingOperations().createAccount(1, null));

        ResultSet noCustomer = JdbcTestSupport.rows();
        BankingOperations missingOwner = service(JdbcTestSupport.connection(JdbcTestSupport.sequence(
                JdbcTestSupport.statement(noCustomer, 0))));
        assertThrows(CustomerNotFoundException.class, () -> missingOwner.createAccount(99, AccountType.CURRENT));

        ResultSet owner = JdbcTestSupport.rows(JdbcTestSupport.row("customer_name", "Ada"));
        PreparedStatement insert = JdbcTestSupport.statement(null, 1);
        BankingOperations operations = service(JdbcTestSupport.connection(JdbcTestSupport.sequence(
                JdbcTestSupport.statement(owner, 0), insert)));

        Account account = operations.createAccount(12, AccountType.SAVINGS);

        assertTrue(account.getAccountNumber() >= 100_000_000_000L);
        assertEquals(12, account.getCustomerId());
        assertEquals("Ada", account.getCustomerName());
        assertEquals(AccountType.SAVINGS, account.getType());
        assertEquals(new BigDecimal("0.00"), account.getBalance());
    }

    @Test
    void retriesAccountNumberCollisionsAndStopsAfterFiveAttempts() throws Exception {
        ResultSet owner = JdbcTestSupport.rows(JdbcTestSupport.row("customer_name", "Ada"));
        PreparedStatement duplicate = JdbcTestSupport.statement(null, 0);
        when(duplicate.executeUpdate()).thenThrow(new SQLIntegrityConstraintViolationException("duplicate"));
        PreparedStatement success = JdbcTestSupport.statement(null, 1);
        BankingOperations retry = service(JdbcTestSupport.connection(JdbcTestSupport.sequence(
                JdbcTestSupport.statement(owner, 0), duplicate, success)));
        assertTrue(retry.createAccount(12, AccountType.CURRENT).getAccountNumber() > 0);

        ResultSet secondOwner = JdbcTestSupport.rows(JdbcTestSupport.row("customer_name", "Ada"));
        PreparedStatement[] duplicates = new PreparedStatement[5];
        for (int index = 0; index < duplicates.length; index++) {
            duplicates[index] = JdbcTestSupport.statement(null, 0);
            when(duplicates[index].executeUpdate())
                    .thenThrow(new SQLIntegrityConstraintViolationException("duplicate"));
        }
        PreparedStatement[] sequence = new PreparedStatement[6];
        sequence[0] = JdbcTestSupport.statement(secondOwner, 0);
        System.arraycopy(duplicates, 0, sequence, 1, duplicates.length);
        BankingOperations exhausted = service(JdbcTestSupport.connection(JdbcTestSupport.sequence(sequence)));
        assertThrows(SQLException.class, () -> exhausted.createAccount(12, AccountType.SAVINGS));
    }

    @Test
    void findsAccountsOrReturnsEmpty() throws Exception {
        ResultSet found = JdbcTestSupport.rows(JdbcTestSupport.row("account_number", ACCOUNT_A, "customer_id", 12,
                "customer_name", "Ada", "account_type", "CURRENT", "balance", new BigDecimal("9.50"),
                "created_date", Date.valueOf("2026-12-18")));
        ResultSet missing = JdbcTestSupport.rows();
        BankingOperations operations = service(JdbcTestSupport.connection(JdbcTestSupport.sequence(
                JdbcTestSupport.statement(found, 0), JdbcTestSupport.statement(missing, 0))));

        Optional<Account> result = operations.findAccountByNumber(ACCOUNT_A);
        Optional<Account> absent = operations.findAccountByNumber(999L);

        assertEquals(AccountType.CURRENT, result.get().getType());
        assertEquals(new BigDecimal("9.50"), result.get().getBalance());
        assertFalse(absent.isPresent());
    }

    @Test
    void propagatesResourceCloseFailuresFromAccountLookup() throws Exception {
        ResultSet resultSetFailure = JdbcTestSupport.rows();
        doThrow(new SQLException("result close failed")).when(resultSetFailure).close();
        Connection resultSetConnection = JdbcTestSupport.connection(JdbcTestSupport.sequence(
                JdbcTestSupport.statement(resultSetFailure, 0)));
        assertThrows(SQLException.class, () -> service(resultSetConnection).findAccountByNumber(ACCOUNT_A));

        PreparedStatement statementFailure = JdbcTestSupport.statement(JdbcTestSupport.rows(), 0);
        doThrow(new SQLException("statement close failed")).when(statementFailure).close();
        Connection statementConnection = JdbcTestSupport.connection(JdbcTestSupport.sequence(statementFailure));
        assertThrows(SQLException.class, () -> service(statementConnection).findAccountByNumber(ACCOUNT_A));

        Connection connectionFailure = JdbcTestSupport.connection(JdbcTestSupport.sequence(
                JdbcTestSupport.statement(JdbcTestSupport.rows(), 0)));
        doThrow(new SQLException("connection close failed")).when(connectionFailure).close();
        assertThrows(SQLException.class, () -> service(connectionFailure).findAccountByNumber(ACCOUNT_A));
    }

    @Test
    void suppressesCloseFailuresWhenAccountLookupAlreadyFailed() throws Exception {
        ResultSet resultFailure = mock(ResultSet.class);
        when(resultFailure.next()).thenThrow(new SQLException("query failed"));
        doThrow(new SQLException("result close failed")).when(resultFailure).close();
        PreparedStatement statementFailure = mock(PreparedStatement.class);
        when(statementFailure.executeQuery()).thenReturn(resultFailure);
        doThrow(new SQLException("statement close failed")).when(statementFailure).close();
        Connection connectionFailure = JdbcTestSupport.connection(JdbcTestSupport.sequence(statementFailure));
        doThrow(new SQLException("connection close failed")).when(connectionFailure).close();

        SQLException failure = assertThrows(SQLException.class,
                () -> service(connectionFailure).findAccountByNumber(ACCOUNT_A));

        assertEquals(3, failure.getSuppressed().length);
    }

    @Test
    void handlesNullJdbcResourcesDuringAccountLookup() throws Exception {
        assertThrows(NullPointerException.class, () -> service(null).findAccountByNumber(ACCOUNT_A));
        Connection noStatement = JdbcTestSupport.connection(sql -> null);
        assertThrows(NullPointerException.class, () -> service(noStatement).findAccountByNumber(ACCOUNT_A));
        Connection noResultSet = JdbcTestSupport.connection(JdbcTestSupport.sequence(mock(PreparedStatement.class)));
        assertThrows(NullPointerException.class, () -> service(noResultSet).findAccountByNumber(ACCOUNT_A));
    }

    @Test
    void getsBalanceOrReportsMissingAccount() throws Exception {
        ResultSet balance = JdbcTestSupport.rows(JdbcTestSupport.row("balance", new BigDecimal("42.00")));
        ResultSet missing = JdbcTestSupport.rows();
        BankingOperations operations = service(JdbcTestSupport.connection(JdbcTestSupport.sequence(
                JdbcTestSupport.statement(balance, 0), JdbcTestSupport.statement(missing, 0))));

        assertEquals(new BigDecimal("42.00"), operations.getBalance(ACCOUNT_A));
        assertThrows(InvalidAccountException.class, () -> operations.getBalance(ACCOUNT_B));
    }

    @Test
    void depositsAtomicallyAndRejectsMissingAccounts() throws Exception {
        PreparedStatement update = JdbcTestSupport.statement(null, 1);
        PreparedStatement history = JdbcTestSupport.statement(null, 1);
        Connection successConnection = JdbcTestSupport.connection(JdbcTestSupport.sequence(update, history));
        service(successConnection).deposit(ACCOUNT_A, TEN);
        verify(successConnection).commit();
        verify(history).setString(eq(3), argThat(value -> value.startsWith("DEP-")));

        Connection missingConnection = JdbcTestSupport.connection(
                sql -> JdbcTestSupport.statement(null, 0));
        assertThrows(InvalidAccountException.class, () -> service(missingConnection).deposit(ACCOUNT_A, TEN));
        verify(missingConnection).rollback();
    }

    @Test
    void rejectsInvalidAccountNumbersAndAmountsForDeposits() {
        BankingOperations operations = new BankingOperations();
        assertThrows(BankingException.class, () -> operations.deposit(0, TEN));
        assertThrows(BankingException.class, () -> operations.deposit(ACCOUNT_A, null));
        assertThrows(BankingException.class, () -> operations.deposit(ACCOUNT_A, BigDecimal.ZERO));
        assertThrows(BankingException.class, () -> operations.deposit(ACCOUNT_A, new BigDecimal("1.001")));
        assertThrows(BankingException.class, () -> operations.deposit(ACCOUNT_A, new BigDecimal("10000000000.00")));
    }

    @Test
    void withdrawsAndDistinguishesMissingAccountFromLowBalance() throws Exception {
        PreparedStatement update = JdbcTestSupport.statement(null, 1);
        PreparedStatement history = JdbcTestSupport.statement(null, 1);
        Connection success = JdbcTestSupport.connection(JdbcTestSupport.sequence(update, history));
        service(success).withdraw(ACCOUNT_A, TEN);
        verify(success).commit();

        ResultSet balance = JdbcTestSupport.rows(JdbcTestSupport.row("balance", new BigDecimal("5.00")));
        Connection lowBalance = JdbcTestSupport.connection(JdbcTestSupport.sequence(
                JdbcTestSupport.statement(null, 0), JdbcTestSupport.statement(balance, 0)));
        assertThrows(InsufficientBalanceException.class, () -> service(lowBalance).withdraw(ACCOUNT_A, TEN));
        verify(lowBalance).rollback();

        ResultSet noBalance = JdbcTestSupport.rows();
        Connection absent = JdbcTestSupport.connection(JdbcTestSupport.sequence(
                JdbcTestSupport.statement(null, 0), JdbcTestSupport.statement(noBalance, 0)));
        assertThrows(InvalidAccountException.class, () -> service(absent).withdraw(ACCOUNT_A, TEN));
    }

    @Test
    void rollsBackSqlFailuresAndPreservesRollbackErrors() throws Exception {
        PreparedStatement update = mock(PreparedStatement.class);
        when(update.executeUpdate()).thenThrow(new SQLException("update failed"));
        Connection updateFailure = JdbcTestSupport.connection(JdbcTestSupport.sequence(update));
        assertThrows(SQLException.class, () -> service(updateFailure).deposit(ACCOUNT_A, TEN));
        verify(updateFailure).rollback();

        ResultSet lowBalance = JdbcTestSupport.rows(JdbcTestSupport.row("balance", new BigDecimal("1.00")));
        Connection rollbackFailure = JdbcTestSupport.connection(JdbcTestSupport.sequence(
                JdbcTestSupport.statement(null, 0), JdbcTestSupport.statement(lowBalance, 0)));
        doThrow(new SQLException("rollback failed")).when(rollbackFailure).rollback();
        InsufficientBalanceException failure = assertThrows(InsufficientBalanceException.class,
                () -> service(rollbackFailure).withdraw(ACCOUNT_A, TEN));
        assertEquals(1, failure.getSuppressed().length);
    }

    @Test
    void validatesTransferArgumentsAndMovesFundsAtomically() throws Exception {
        BankingOperations validationOnly = new BankingOperations();
        assertThrows(BankingException.class, () -> validationOnly.transfer(0, ACCOUNT_B, TEN));
        assertThrows(BankingException.class, () -> validationOnly.transfer(ACCOUNT_A, 0, TEN));
        assertThrows(BankingException.class, () -> validationOnly.transfer(ACCOUNT_A, ACCOUNT_A, TEN));
        assertThrows(BankingException.class, () -> validationOnly.transfer(ACCOUNT_A, ACCOUNT_B, null));

        ResultSet balances = JdbcTestSupport.rows(
                JdbcTestSupport.row("account_number", ACCOUNT_A, "balance", new BigDecimal("40.00")),
                JdbcTestSupport.row("account_number", ACCOUNT_B, "balance", new BigDecimal("10.00")));
        PreparedStatement lock = JdbcTestSupport.statement(balances, 0);
        PreparedStatement debit = JdbcTestSupport.statement(null, 1);
        PreparedStatement credit = JdbcTestSupport.statement(null, 1);
        PreparedStatement outgoing = JdbcTestSupport.statement(null, 1);
        PreparedStatement incoming = JdbcTestSupport.statement(null, 1);
        Connection connection = JdbcTestSupport.connection(JdbcTestSupport.sequence(lock, debit, credit, outgoing, incoming));

        service(connection).transfer(ACCOUNT_A, ACCOUNT_B, TEN);

        verify(connection).commit();
        verify(debit).setBigDecimal(1, new BigDecimal("30.00"));
        verify(credit).setBigDecimal(1, new BigDecimal("20.00"));
        ArgumentCaptor<String> reference = ArgumentCaptor.forClass(String.class);
        verify(outgoing).setString(eq(3), reference.capture());
        verify(incoming).setString(3, reference.getValue());
    }

    @Test
    void transferFailuresForMissingAccountsAndLowBalanceRollBack() throws Exception {
        ResultSet receiverOnly = JdbcTestSupport.rows(
                JdbcTestSupport.row("account_number", ACCOUNT_B, "balance", new BigDecimal("10.00")));
        Connection missingSender = JdbcTestSupport.connection(JdbcTestSupport.sequence(
                JdbcTestSupport.statement(receiverOnly, 0)));
        assertThrows(InvalidAccountException.class, () -> service(missingSender).transfer(ACCOUNT_A, ACCOUNT_B, TEN));
        verify(missingSender).rollback();

        ResultSet senderOnly = JdbcTestSupport.rows(
                JdbcTestSupport.row("account_number", ACCOUNT_A, "balance", new BigDecimal("40.00")));
        Connection missingReceiver = JdbcTestSupport.connection(JdbcTestSupport.sequence(
                JdbcTestSupport.statement(senderOnly, 0)));
        assertThrows(InvalidAccountException.class, () -> service(missingReceiver).transfer(ACCOUNT_A, ACCOUNT_B, TEN));

        ResultSet lowSender = JdbcTestSupport.rows(
                JdbcTestSupport.row("account_number", ACCOUNT_A, "balance", new BigDecimal("5.00")),
                JdbcTestSupport.row("account_number", ACCOUNT_B, "balance", new BigDecimal("10.00")));
        Connection lowBalance = JdbcTestSupport.connection(JdbcTestSupport.sequence(
                JdbcTestSupport.statement(lowSender, 0)));
        assertThrows(InsufficientBalanceException.class,
                () -> service(lowBalance).transfer(ACCOUNT_A, ACCOUNT_B, TEN));
    }

    @Test
    void transferRollsBackWhenAnUpdateOrHistoryInsertFails() throws Exception {
        ResultSet balances = twoBalances();
        Connection failedUpdate = JdbcTestSupport.connection(JdbcTestSupport.sequence(
                JdbcTestSupport.statement(balances, 0), JdbcTestSupport.statement(null, 0)));
        assertThrows(SQLException.class, () -> service(failedUpdate).transfer(ACCOUNT_A, ACCOUNT_B, TEN));
        verify(failedUpdate).rollback();

        ResultSet secondBalances = twoBalances();
        PreparedStatement outgoing = mock(PreparedStatement.class);
        when(outgoing.executeUpdate()).thenThrow(new SQLException("history insert failed"));
        Connection failedInsert = JdbcTestSupport.connection(JdbcTestSupport.sequence(
                JdbcTestSupport.statement(secondBalances, 0), JdbcTestSupport.statement(null, 1),
                JdbcTestSupport.statement(null, 1), outgoing));
        assertThrows(SQLException.class, () -> service(failedInsert).transfer(ACCOUNT_A, ACCOUNT_B, TEN));
        verify(failedInsert).rollback();
    }

    @Test
    void readsHistoryAndBuildsTransactionTotals() throws Exception {
        Timestamp time = Timestamp.valueOf(LocalDateTime.of(2026, 12, 18, 11, 0));
        ResultSet exists = JdbcTestSupport.rows(JdbcTestSupport.row("exists", 1));
        ResultSet transactions = JdbcTestSupport.rows(
                JdbcTestSupport.row("transaction_id", 1L, "account_number", ACCOUNT_A,
                        "transaction_type", "DEPOSIT", "amount", new BigDecimal("10.00"),
                        "transaction_reference", "DEP-one", "transaction_date", time),
                JdbcTestSupport.row("transaction_id", 2L, "account_number", ACCOUNT_A,
                        "transaction_type", "DEPOSIT", "amount", new BigDecimal("5.00"),
                        "transaction_reference", "DEP-two", "transaction_date", null),
                JdbcTestSupport.row("transaction_id", 3L, "account_number", ACCOUNT_A,
                        "transaction_type", "TRANSFER_OUT", "amount", new BigDecimal("2.00"),
                        "transaction_reference", "TRF-three", "transaction_date", time));
        ResultSet summaryExists = JdbcTestSupport.rows(JdbcTestSupport.row("exists", 1));
        ResultSet summaryRows = JdbcTestSupport.rows(
                JdbcTestSupport.row("transaction_id", 4L, "account_number", ACCOUNT_A,
                        "transaction_type", "DEPOSIT", "amount", new BigDecimal("10.00"),
                        "transaction_reference", "DEP-four", "transaction_date", time),
                JdbcTestSupport.row("transaction_id", 5L, "account_number", ACCOUNT_A,
                        "transaction_type", "DEPOSIT", "amount", new BigDecimal("5.00"),
                        "transaction_reference", "DEP-five", "transaction_date", null),
                JdbcTestSupport.row("transaction_id", 6L, "account_number", ACCOUNT_A,
                        "transaction_type", "TRANSFER_OUT", "amount", new BigDecimal("2.00"),
                        "transaction_reference", "TRF-six", "transaction_date", time));
        Connection connection = JdbcTestSupport.connection(JdbcTestSupport.sequence(
                JdbcTestSupport.statement(exists, 0), JdbcTestSupport.statement(transactions, 0),
                JdbcTestSupport.statement(summaryExists, 0), JdbcTestSupport.statement(summaryRows, 0)));
        BankingOperations operations = service(connection);

        List<Transaction> history = operations.getTransactionHistory(ACCOUNT_A);
        Map<TransactionType, BigDecimal> totals = operations.getTransactionSummary(ACCOUNT_A);

        assertEquals(3, history.size());
        assertEquals(LocalDateTime.of(2026, 12, 18, 11, 0), history.get(0).getDateTime());
        assertNull(history.get(1).getDateTime());
        assertEquals(new BigDecimal("15.00"), totals.get(TransactionType.DEPOSIT));
        assertEquals(new BigDecimal("2.00"), totals.get(TransactionType.TRANSFER_OUT));
    }

    @Test
    void rejectsInvalidHistoryAccountsAndReturnsEmptyHistory() throws Exception {
        assertThrows(BankingException.class, () -> new BankingOperations().getTransactionHistory(0));
        ResultSet missing = JdbcTestSupport.rows();
        Connection absent = JdbcTestSupport.connection(JdbcTestSupport.sequence(
                JdbcTestSupport.statement(missing, 0)));
        assertThrows(InvalidAccountException.class, () -> service(absent).getTransactionHistory(ACCOUNT_A));

        ResultSet exists = JdbcTestSupport.rows(JdbcTestSupport.row("exists", 1));
        ResultSet noTransactions = JdbcTestSupport.rows();
        Connection empty = JdbcTestSupport.connection(JdbcTestSupport.sequence(
                JdbcTestSupport.statement(exists, 0), JdbcTestSupport.statement(noTransactions, 0)));
        assertTrue(service(empty).getTransactionHistory(ACCOUNT_A).isEmpty());
    }

    private static BankingOperations service(Connection connection) {
        return new BankingOperations(() -> connection);
    }

    private static ResultSet twoBalances() throws SQLException {
        return JdbcTestSupport.rows(
                JdbcTestSupport.row("account_number", ACCOUNT_A, "balance", new BigDecimal("40.00")),
                JdbcTestSupport.row("account_number", ACCOUNT_B, "balance", new BigDecimal("10.00")));
    }
}
