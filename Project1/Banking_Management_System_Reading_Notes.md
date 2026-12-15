# Banking Management System Project Notes

## Scope

The assignment is a beginner-to-intermediate, console-based application using Core Java 8, JDBC, and MySQL. The current project must stay a simple Core Java application. MVC packages, Spring, REST APIs, and a web front end are outside this phase.

## Required banking features

- Create customers and view customer details.
- Create Savings or Current accounts for existing customers and view account details.
- Deposit, withdraw, check balances, and transfer funds between accounts.
- Show each account's deposit, withdrawal, and transfer history.

## Data model

- `customers`: generated customer ID, name, unique email, and phone.
- `accounts`: unique account number, customer ID foreign key, account type, decimal balance, and creation date.
- `transactions`: account number, type, amount, reference, and timestamp.
- A transfer is represented by two transaction rows with a shared reference: a debit on the sender and a credit on the receiver.

## Business rules to enforce

- Email and account number must be unique; an account must belong to an existing customer.
- Deposits and withdrawals must be greater than zero.
- A withdrawal cannot exceed the available balance.
- A transfer requires two existing, distinct accounts and enough sender funds.
- Transfers are atomic: update both balances and write both transaction rows in one JDBC transaction. Commit only when all steps succeed; otherwise roll everything back.
- Invalid menu choices and malformed input should not terminate the program unexpectedly.
- Every successful operation needs a transaction history record.

## Suggested organization

Use `Main.java`, a `BankOperations` interface, model classes for Customer/Account/Transaction, an operations implementation, JDBC connection utilities, custom exceptions, and small input/account-number utilities. Keep model classes focused on data and basic behavior. The brief says JDBC calls belong directly in the banking operations implementation for this learning project; do not add controller/service/repository/view or MVC layers.

## Development order

1. Define Customer, Account, and Transaction classes.
2. Build the menu and console input flow.
3. Implement customer and account creation in memory.
4. Connect to MySQL, then implement JDBC reads/writes with PreparedStatement and ResultSet.
5. Add deposits, withdrawals, validation, and exceptions.
6. Implement transfer with commit/rollback.
7. Add transaction history and Java 8 collection/stream summaries.
8. Test invalid inputs and failure cases.

## Key implementation decision

Fund transfer needs one connection with auto-commit disabled. Within that transaction, verify and debit the sender, credit the receiver, insert both history rows under one reference, then commit. If any step fails, roll back the entire unit of work. The brief does not define overdraft or other Savings/Current-specific policies, so those should not be invented for the initial implementation.
