# Banking Management System

Core Java 8 console application using JDBC and MySQL. It supports customer and account creation, customer lookup, deposits, withdrawals, balance checks, transfers, transaction history, and transaction totals.

The project follows the brief's simple package structure: JDBC calls are in `operations/BankingOperations.java`; there are no MVC, Spring, REST, or web layers. Savings and Current accounts use the same rules because the assignment does not define different policies. Money uses `BigDecimal`. Transfers use one database transaction and two history rows sharing a reference.

## 1. Start the local MySQL database

From this folder, start the existing local database stack:

```powershell
docker compose --env-file ..\database-labs\.env.local -f ..\database-labs\compose.yaml up -d
```

Create `banking_db` and grant the stack's local MySQL user access:

```powershell
.\database\setup-local.ps1
```

This creates tables only when they do not already exist; it does not drop or reset existing data.

## 2. Configure the connection

Copy `config/db.properties.example` to `config/db.properties`. Keep the actual file private; `.gitignore` excludes it. Use the `MYSQL_USER` and `MYSQL_PASSWORD` values from `..\database-labs\.env.local` and the default URL shown in the example.

You can also set `BANKING_DB_URL`, `BANKING_DB_USER`, and `BANKING_DB_PASSWORD` as environment variables. Environment values override the properties file.

## 3. Compile and run

If `mvn` is installed, import the project using `pom.xml`; it declares MySQL Connector/J 26.10.0. Otherwise, the provided PowerShell runner compiles for Java 8 and uses the connector already downloaded for the Week 4 JDBC lab:

```powershell
.\run.ps1 -CompileOnly
.\run.ps1
```

To use a different driver jar with the script, set `BANKING_JDBC_JAR` to its path. MySQL documents Connector/J 26.10 as compatible with MySQL 8.4+ and JRE 8+ ([compatibility table](https://dev.mysql.com/doc/connector-j/en/connector-j-versions.html)).

## Menu

1. Create customer
2. Create Savings or Current account
3. View customer details
4. Deposit money
5. Withdraw money
6. Check account balance and details
7. Transfer money
8. View account transaction history and totals
9. Exit

The account history labels transfers as `TRANSFER_OUT` and `TRANSFER_IN`, making the debit and credit sides clear while retaining the shared reference required by the assignment.
