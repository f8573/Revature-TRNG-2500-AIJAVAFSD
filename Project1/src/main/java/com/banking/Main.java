package com.banking;

import com.banking.database.DBConnection;
import com.banking.exception.BankingException;
import com.banking.model.Account;
import com.banking.model.AccountType;
import com.banking.model.Customer;
import com.banking.model.Transaction;
import com.banking.model.TransactionType;
import com.banking.operations.BankingOperations;
import com.banking.utility.InputUtility;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;
import java.util.Optional;
import java.util.Scanner;
import java.util.Locale;
import java.util.logging.Level;
import java.util.logging.Logger;

/** Console entry point for the Banking Management System. */
public final class Main {
    private static final Logger LOGGER = Logger.getLogger(Main.class.getName());
    private static final DateTimeFormatter DATE_TIME_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final BankOperations operations;
    private final InputUtility input;

    Main(BankOperations operations, Scanner scanner) {
        this.operations = operations;
        this.input = new InputUtility(scanner);
    }

    public static void main(String[] args) {
        launch(DBConnection::getConnection);
    }

    static void launch(ConnectionFactory connectionFactory) {
        try (Connection ignored = connectionFactory.openConnection()) {
            System.out.println("Connected to the banking database.");
        } catch (SQLException ex) {
            System.err.println("Cannot connect to MySQL. Create banking_db and configure config/db.properties.");
            LOGGER.log(Level.SEVERE, "Database connection failed. SQL state {0}, vendor code {1}.",
                    new Object[]{ex.getSQLState(), ex.getErrorCode()});
            return;
        }

        try (Scanner scanner = new Scanner(System.in)) {
            new Main(new BankingOperations(), scanner).run();
        }
    }

    void run() {
        boolean running = true;
        while (running) {
            printMenu();
            try {
                int choice = input.readInt("Enter your choice: ");
                switch (choice) {
                    case 1:
                        createCustomer();
                        break;
                    case 2:
                        createAccount();
                        break;
                    case 3:
                        viewCustomer();
                        break;
                    case 4:
                        deposit();
                        break;
                    case 5:
                        withdraw();
                        break;
                    case 6:
                        checkBalance();
                        break;
                    case 7:
                        transfer();
                        break;
                    case 8:
                        viewHistory();
                        break;
                    case 9:
                        running = false;
                        System.out.println("Goodbye.");
                        break;
                    default:
                        System.out.println("Choose a number from 1 through 9.");
                        break;
                }
            } catch (BankingException ex) {
                System.out.println("Operation not completed: " + ex.getMessage());
            } catch (SQLException ex) {
                System.out.println("Database operation failed. Please check the database and try again.");
                LOGGER.log(Level.SEVERE, "Banking operation failed. SQL state {0}, vendor code {1}.",
                        new Object[]{ex.getSQLState(), ex.getErrorCode()});
            } catch (NoSuchElementException ex) {
                System.out.println("No more input was provided. Goodbye.");
                running = false;
            }
        }
    }

    private void createCustomer() throws SQLException, BankingException {
        String name = input.readRequiredText("Customer name: ", 100);
        String email = input.readEmail("Email: ");
        String phone = input.readPhone("Phone: ");
        Customer customer = operations.createCustomer(name, email, phone);
        System.out.println("Customer created.");
        printCustomer(customer);
    }

    private void createAccount() throws SQLException, BankingException {
        int customerId = input.readPositiveInt("Customer ID: ");
        AccountType accountType = input.readAccountType();
        Account account = operations.createAccount(customerId, accountType);
        System.out.println("Account created with a zero balance.");
        printAccount(account);
    }

    private void viewCustomer() throws SQLException {
        int customerId = input.readPositiveInt("Customer ID: ");
        Optional<Customer> customer = operations.findCustomerById(customerId);
        if (customer.isPresent()) {
            printCustomer(customer.get());
        } else {
            System.out.println("No customer has ID " + customerId + ".");
        }
    }

    private void deposit() throws SQLException, BankingException {
        long accountNumber = input.readPositiveLong("Account number: ");
        BigDecimal amount = input.readPositiveAmount("Deposit amount: ");
        operations.deposit(accountNumber, amount);
        System.out.println("Deposit completed. New balance: $" + money(operations.getBalance(accountNumber)));
    }

    private void withdraw() throws SQLException, BankingException {
        long accountNumber = input.readPositiveLong("Account number: ");
        BigDecimal amount = input.readPositiveAmount("Withdrawal amount: ");
        operations.withdraw(accountNumber, amount);
        System.out.println("Withdrawal completed. New balance: $" + money(operations.getBalance(accountNumber)));
    }

    private void checkBalance() throws SQLException, BankingException {
        long accountNumber = input.readPositiveLong("Account number: ");
        Optional<Account> account = operations.findAccountByNumber(accountNumber);
        if (!account.isPresent()) {
            throw new com.banking.exception.InvalidAccountException("Account " + accountNumber + " was not found.");
        }
        printAccount(account.get());
        System.out.println("Current balance: $" + money(operations.getBalance(accountNumber)));
    }

    private void transfer() throws SQLException, BankingException {
        long sender = input.readPositiveLong("From account number: ");
        long receiver = input.readPositiveLong("To account number: ");
        BigDecimal amount = input.readPositiveAmount("Transfer amount: ");
        operations.transfer(sender, receiver, amount);
        System.out.println("Transfer completed. Sender balance: $" + money(operations.getBalance(sender)));
    }

    private void viewHistory() throws SQLException, BankingException {
        long accountNumber = input.readPositiveLong("Account number: ");
        List<Transaction> transactions = operations.getTransactionHistory(accountNumber);
        if (transactions.isEmpty()) {
            System.out.println("No transactions have been recorded for this account.");
        } else {
            System.out.printf("%n%-20s %-16s %12s  %s%n", "Date", "Type", "Amount", "Reference");
            System.out.println("----------------------------------------------------------------------------------");
            for (Transaction transaction : transactions) {
                String signedAmount = transaction.getType() == TransactionType.TRANSFER_OUT
                        ? "-" + money(transaction.getAmount()) : money(transaction.getAmount());
                System.out.printf("%-20s %-16s %12s  %s%n",
                        transaction.getDateTime().format(DATE_TIME_FORMAT),
                        transaction.getType(), signedAmount, transaction.getReference());
            }
        }

        Map<TransactionType, BigDecimal> summary = operations.getTransactionSummary(accountNumber);
        System.out.println("\nTransaction totals by type:");
        for (TransactionType type : TransactionType.values()) {
            BigDecimal total = summary.get(type);
            if (total != null) {
                System.out.printf("  %-16s $%s%n", type, money(total));
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n====================================");
        System.out.println("       BANKING MANAGEMENT SYSTEM");
        System.out.println("====================================");
        System.out.println("1. Create Customer");
        System.out.println("2. Create Bank Account");
        System.out.println("3. View Customer Details");
        System.out.println("4. Deposit Money");
        System.out.println("5. Withdraw Money");
        System.out.println("6. Check Account Balance");
        System.out.println("7. Transfer Money");
        System.out.println("8. View Transaction History");
        System.out.println("9. Exit");
    }

    private static void printCustomer(Customer customer) {
        System.out.println("Customer ID: " + customer.getCustomerId());
        System.out.println("Name: " + customer.getName());
        System.out.println("Email: " + customer.getEmail());
        System.out.println("Phone: " + customer.getPhone());
    }

    private static void printAccount(Account account) {
        System.out.println("Account number: " + account.getAccountNumber());
        System.out.println("Customer: " + account.getCustomerName() + " (ID " + account.getCustomerId() + ")");
        System.out.println("Type: " + account.getType());
        System.out.println("Created: " + account.getCreatedDate());
        System.out.println("Balance: $" + money(account.getBalance()));
    }

    private static String money(BigDecimal amount) {
        return String.format(Locale.US, "%.2f", amount);
    }

    @FunctionalInterface
    interface ConnectionFactory {
        Connection openConnection() throws SQLException;
    }
}
