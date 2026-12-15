package com.banking;

import com.banking.exception.BankingException;
import com.banking.model.Account;
import com.banking.model.AccountType;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;

import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/** Operations offered by the console banking application. */
public interface BankOperations {
    Customer createCustomer(String name, String email, String phone) throws SQLException, BankingException;

    Optional<Customer> findCustomerById(int customerId) throws SQLException;

    Account createAccount(int customerId, AccountType accountType) throws SQLException, BankingException;

    Optional<Account> findAccountByNumber(long accountNumber) throws SQLException;

    BigDecimal getBalance(long accountNumber) throws SQLException, BankingException;

    void deposit(long accountNumber, BigDecimal amount) throws SQLException, BankingException;

    void withdraw(long accountNumber, BigDecimal amount) throws SQLException, BankingException;

    void transfer(long senderAccountNumber, long receiverAccountNumber, BigDecimal amount)
            throws SQLException, BankingException;

    List<Transaction> getTransactionHistory(long accountNumber) throws SQLException, BankingException;

    Map<TransactionType, BigDecimal> getTransactionSummary(long accountNumber)
            throws SQLException, BankingException;
}
