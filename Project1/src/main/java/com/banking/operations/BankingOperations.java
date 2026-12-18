package com.banking.operations;

import com.banking.BankOperations;
import com.banking.database.DBConnection;
import com.banking.exception.BankingException;
import com.banking.exception.CustomerNotFoundException;
import com.banking.exception.InsufficientBalanceException;
import com.banking.exception.InvalidAccountException;
import com.banking.model.Account;
import com.banking.model.AccountType;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;
import com.banking.utility.AccountNumberGenerator;
import com.banking.utility.InputSanitizer;
import com.banking.utility.TransactionReferenceGenerator;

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
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.stream.Collectors;
import java.util.function.Function;

/** JDBC implementation of the banking operations. SQL stays in this class for the learning project. */
public final class BankingOperations implements BankOperations {
    private static final BigDecimal ZERO = new BigDecimal("0.00");
    private static final BigDecimal MAXIMUM_AMOUNT = new BigDecimal("9999999999.99");
    private final ConnectionFactory connectionFactory;

    public BankingOperations() {
        this(DBConnection::getConnection);
    }

    BankingOperations(ConnectionFactory connectionFactory) {
        this.connectionFactory = Objects.requireNonNull(connectionFactory, "Connection factory is required.");
    }

    @Override
    public Customer createCustomer(String name, String email, String phone) throws SQLException, BankingException {
        String cleanName = validated(name, value -> InputSanitizer.customerName(value, 100));
        String cleanEmail = validated(email, InputSanitizer::email);
        String cleanPhone = validated(phone, InputSanitizer::phone);

        String sql = "INSERT INTO customers (customer_name, email, phone) VALUES (?, ?, ?)";
        try (Connection connection = connectionFactory.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql, PreparedStatement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, cleanName);
            statement.setString(2, cleanEmail);
            statement.setString(3, cleanPhone);
            statement.executeUpdate();
            try (ResultSet keys = statement.getGeneratedKeys()) {
                if (!keys.next()) {
                    throw new SQLException("MySQL did not return the new customer ID.");
                }
                return new Customer(keys.getInt(1), cleanName, cleanEmail, cleanPhone);
            }
        } catch (SQLIntegrityConstraintViolationException ex) {
            throw new BankingException("That email address is already registered.");
        }
    }

    @Override
    public Optional<Customer> findCustomerById(int customerId) throws SQLException {
        String sql = "SELECT customer_id, customer_name, email, phone FROM customers WHERE customer_id = ?";
        Optional<Customer> customer = Optional.empty();
        try (Connection connection = connectionFactory.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setInt(1, customerId);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    customer = Optional.of(mapCustomer(result));
                }
            }
        }
        return customer;
    }

    @Override
    public Account createAccount(int customerId, AccountType accountType) throws SQLException, BankingException {
        if (customerId <= 0) {
            throw new BankingException("Customer ID must be greater than zero.");
        }
        if (accountType == null) {
            throw new BankingException("Choose Savings or Current account type.");
        }

        try (Connection connection = connectionFactory.openConnection()) {
            String customerName = findCustomerName(connection, customerId);
            if (customerName == null) {
                throw new CustomerNotFoundException("Customer " + customerId + " was not found.");
            }

            String sql = "INSERT INTO accounts (account_number, customer_id, account_type, balance, created_date) "
                    + "VALUES (?, ?, ?, ?, ?)";
            for (int attempt = 0; ; attempt++) {
                long accountNumber = AccountNumberGenerator.generate();
                try (PreparedStatement statement = connection.prepareStatement(sql)) {
                    statement.setLong(1, accountNumber);
                    statement.setInt(2, customerId);
                    statement.setString(3, accountType.name());
                    statement.setBigDecimal(4, ZERO);
                    statement.setDate(5, Date.valueOf(LocalDate.now()));
                    statement.executeUpdate();
                    return new Account(accountNumber, customerId, customerName, accountType, ZERO, LocalDate.now());
                } catch (SQLIntegrityConstraintViolationException ex) {
                    if (attempt == 4) {
                        throw new SQLException("Could not generate a unique account number after five attempts.", ex);
                    }
                }
            }
        }
    }

    @Override
    public Optional<Account> findAccountByNumber(long accountNumber) throws SQLException {
        String sql = "SELECT a.account_number, a.customer_id, c.customer_name, a.account_type, a.balance, "
                + "a.created_date FROM accounts a JOIN customers c ON c.customer_id = a.customer_id "
                + "WHERE a.account_number = ?";
        Optional<Account> account = Optional.empty();
        try (Connection connection = connectionFactory.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, accountNumber);
            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    account = Optional.of(mapAccount(result));
                }
            }
        }
        return account;
    }

    @Override
    public BigDecimal getBalance(long accountNumber) throws SQLException, BankingException {
        String sql = "SELECT balance FROM accounts WHERE account_number = ?";
        try (Connection connection = connectionFactory.openConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, accountNumber);
            try (ResultSet result = statement.executeQuery()) {
                if (!result.next()) {
                    throw new InvalidAccountException("Account " + accountNumber + " was not found.");
                }
                return result.getBigDecimal("balance");
            }
        }
    }

    @Override
    public void deposit(long accountNumber, BigDecimal amount) throws SQLException, BankingException {
        validatePositiveAccountNumber(accountNumber);
        BigDecimal validAmount = validateAmount(amount);
        String reference = TransactionReferenceGenerator.generate("DEP");
        String updateSql = "UPDATE accounts SET balance = balance + ? WHERE account_number = ?";
        String transactionSql = "INSERT INTO transactions "
                + "(account_number, transaction_type, amount, transaction_reference) VALUES (?, 'DEPOSIT', ?, ?)";

        executeAccountTransaction(connection -> {
            try (PreparedStatement update = connection.prepareStatement(updateSql)) {
                update.setBigDecimal(1, validAmount);
                update.setLong(2, accountNumber);
                if (update.executeUpdate() != 1) {
                    throw new InvalidAccountException("Account " + accountNumber + " was not found.");
                }
            }
            insertTransaction(connection, transactionSql, accountNumber, validAmount, reference);
        });
    }

    @Override
    public void withdraw(long accountNumber, BigDecimal amount) throws SQLException, BankingException {
        validatePositiveAccountNumber(accountNumber);
        BigDecimal validAmount = validateAmount(amount);
        String reference = TransactionReferenceGenerator.generate("WDR");
        String updateSql = "UPDATE accounts SET balance = balance - ? "
                + "WHERE account_number = ? AND balance >= ?";
        String transactionSql = "INSERT INTO transactions "
                + "(account_number, transaction_type, amount, transaction_reference) "
                + "VALUES (?, 'WITHDRAWAL', ?, ?)";

        executeAccountTransaction(connection -> {
            try (PreparedStatement update = connection.prepareStatement(updateSql)) {
                update.setBigDecimal(1, validAmount);
                update.setLong(2, accountNumber);
                update.setBigDecimal(3, validAmount);
                if (update.executeUpdate() != 1) {
                    BigDecimal balance = readBalance(connection, accountNumber);
                    if (balance == null) {
                        throw new InvalidAccountException("Account " + accountNumber + " was not found.");
                    }
                    throw new InsufficientBalanceException("Available balance is $" + balance.toPlainString() + ".");
                }
            }
            insertTransaction(connection, transactionSql, accountNumber, validAmount, reference);
        });
    }

    @Override
    public void transfer(long senderAccountNumber, long receiverAccountNumber, BigDecimal amount)
            throws SQLException, BankingException {
        validatePositiveAccountNumber(senderAccountNumber);
        validatePositiveAccountNumber(receiverAccountNumber);
        if (senderAccountNumber == receiverAccountNumber) {
            throw new BankingException("Choose two different accounts for a transfer.");
        }
        BigDecimal validAmount = validateAmount(amount);
        String reference = TransactionReferenceGenerator.generate("TRF");

        try (Connection connection = connectionFactory.openConnection()) {
            connection.setAutoCommit(false);
            try {
                Map<Long, BigDecimal> balances = lockTransferAccounts(connection,
                        senderAccountNumber, receiverAccountNumber);
                BigDecimal senderBalance = balances.get(senderAccountNumber);
                BigDecimal receiverBalance = balances.get(receiverAccountNumber);
                if (senderBalance == null) {
                    throw new InvalidAccountException("Sender account " + senderAccountNumber + " was not found.");
                }
                if (receiverBalance == null) {
                    throw new InvalidAccountException("Receiver account " + receiverAccountNumber + " was not found.");
                }
                if (senderBalance.compareTo(validAmount) < 0) {
                    throw new InsufficientBalanceException("Available balance is $" + senderBalance.toPlainString() + ".");
                }

                updateBalance(connection, senderAccountNumber, senderBalance.subtract(validAmount));
                updateBalance(connection, receiverAccountNumber, receiverBalance.add(validAmount));
                insertTransaction(connection, "INSERT INTO transactions "
                                + "(account_number, transaction_type, amount, transaction_reference) "
                                + "VALUES (?, 'TRANSFER_OUT', ?, ?)",
                        senderAccountNumber, validAmount, reference);
                insertTransaction(connection, "INSERT INTO transactions "
                                + "(account_number, transaction_type, amount, transaction_reference) "
                                + "VALUES (?, 'TRANSFER_IN', ?, ?)",
                        receiverAccountNumber, validAmount, reference);
                connection.commit();
            } catch (SQLException | BankingException ex) {
                rollback(connection, ex);
                throw ex;
            }
        }
    }

    @Override
    public List<Transaction> getTransactionHistory(long accountNumber) throws SQLException, BankingException {
        validatePositiveAccountNumber(accountNumber);
        String sql = "SELECT transaction_id, account_number, transaction_type, amount, "
                + "transaction_reference, transaction_date FROM transactions "
                + "WHERE account_number = ? ORDER BY transaction_date DESC, transaction_id DESC";
        List<Transaction> transactions = new ArrayList<>();
        try (Connection connection = connectionFactory.openConnection()) {
            if (!accountExists(connection, accountNumber)) {
                throw new InvalidAccountException("Account " + accountNumber + " was not found.");
            }
            try (PreparedStatement statement = connection.prepareStatement(sql)) {
                statement.setLong(1, accountNumber);
                try (ResultSet result = statement.executeQuery()) {
                    while (result.next()) {
                        Timestamp timestamp = result.getTimestamp("transaction_date");
                        LocalDateTime dateTime = timestamp == null ? null : timestamp.toLocalDateTime();
                        transactions.add(new Transaction(
                                result.getLong("transaction_id"),
                                result.getLong("account_number"),
                                TransactionType.valueOf(result.getString("transaction_type")),
                                result.getBigDecimal("amount"),
                                result.getString("transaction_reference"),
                                dateTime));
                    }
                }
            }
        }
        return transactions;
    }

    @Override
    public Map<TransactionType, BigDecimal> getTransactionSummary(long accountNumber)
            throws SQLException, BankingException {
        List<Transaction> history = getTransactionHistory(accountNumber);
        return history.stream().collect(Collectors.groupingBy(
                Transaction::getType,
                () -> new EnumMap<>(TransactionType.class),
                Collectors.mapping(Transaction::getAmount,
                        Collectors.reducing(ZERO, BigDecimal::add))));
    }

    private void executeAccountTransaction(SqlWork work) throws SQLException, BankingException {
        try (Connection connection = connectionFactory.openConnection()) {
            connection.setAutoCommit(false);
            try {
                work.execute(connection);
                connection.commit();
            } catch (SQLException | BankingException ex) {
                rollback(connection, ex);
                throw ex;
            }
        }
    }

    private static Map<Long, BigDecimal> lockTransferAccounts(Connection connection,
                                                               long senderAccountNumber,
                                                               long receiverAccountNumber) throws SQLException {
        String sql = "SELECT account_number, balance FROM accounts "
                + "WHERE account_number IN (?, ?) ORDER BY account_number FOR UPDATE";
        Map<Long, BigDecimal> balances = new java.util.HashMap<>();
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, senderAccountNumber);
            statement.setLong(2, receiverAccountNumber);
            try (ResultSet result = statement.executeQuery()) {
                while (result.next()) {
                    balances.put(result.getLong("account_number"), result.getBigDecimal("balance"));
                }
            }
        }
        return balances;
    }

    private static void updateBalance(Connection connection, long accountNumber, BigDecimal balance)
            throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "UPDATE accounts SET balance = ? WHERE account_number = ?")) {
            statement.setBigDecimal(1, balance);
            statement.setLong(2, accountNumber);
            if (statement.executeUpdate() != 1) {
                throw new SQLException("Locked account " + accountNumber + " disappeared during transfer.");
            }
        }
    }

    private static void insertTransaction(Connection connection, String sql, long accountNumber,
                                          BigDecimal amount, String reference) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            statement.setLong(1, accountNumber);
            statement.setBigDecimal(2, amount);
            statement.setString(3, reference);
            statement.executeUpdate();
        }
    }

    private static BigDecimal readBalance(Connection connection, long accountNumber) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT balance FROM accounts WHERE account_number = ?")) {
            statement.setLong(1, accountNumber);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getBigDecimal("balance") : null;
            }
        }
    }

    private static boolean accountExists(Connection connection, long accountNumber) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT 1 FROM accounts WHERE account_number = ?")) {
            statement.setLong(1, accountNumber);
            try (ResultSet result = statement.executeQuery()) {
                return result.next();
            }
        }
    }

    private static String findCustomerName(Connection connection, int customerId) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement(
                "SELECT customer_name FROM customers WHERE customer_id = ?")) {
            statement.setInt(1, customerId);
            try (ResultSet result = statement.executeQuery()) {
                return result.next() ? result.getString("customer_name") : null;
            }
        }
    }

    private static Customer mapCustomer(ResultSet result) throws SQLException {
        return new Customer(result.getInt("customer_id"), result.getString("customer_name"),
                result.getString("email"), result.getString("phone"));
    }

    private static Account mapAccount(ResultSet result) throws SQLException {
        Date createdDate = result.getDate("created_date");
        return new Account(result.getLong("account_number"), result.getInt("customer_id"),
                result.getString("customer_name"), AccountType.valueOf(result.getString("account_type")),
                result.getBigDecimal("balance"), createdDate.toLocalDate());
    }

    private static String validated(String value, Function<String, String> sanitizer) throws BankingException {
        try {
            return sanitizer.apply(value);
        } catch (IllegalArgumentException ex) {
            throw new BankingException(ex.getMessage());
        }
    }

    private static BigDecimal validateAmount(BigDecimal amount) throws BankingException {
        if (amount == null || amount.signum() <= 0) {
            throw new BankingException("Amount must be greater than zero.");
        }
        if (amount.scale() > 2 || amount.compareTo(MAXIMUM_AMOUNT) > 0) {
            throw new BankingException("Amount must fit DECIMAL(12,2).");
        }
        return amount.setScale(2);
    }

    private static void validatePositiveAccountNumber(long accountNumber) throws BankingException {
        if (accountNumber <= 0) {
            throw new BankingException("Account number must be greater than zero.");
        }
    }

    private static void rollback(Connection connection, Exception original) {
        try {
            connection.rollback();
        } catch (SQLException rollbackError) {
            original.addSuppressed(rollbackError);
        }
    }

    @FunctionalInterface
    interface ConnectionFactory {
        Connection openConnection() throws SQLException;
    }

    @FunctionalInterface
    private interface SqlWork {
        void execute(Connection connection) throws SQLException, BankingException;
    }
}
