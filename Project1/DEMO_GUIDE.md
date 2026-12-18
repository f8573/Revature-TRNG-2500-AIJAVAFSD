# Banking Management System live demo

## Opening explanation

“This is a Java console banking application backed by MySQL. The menu calls a banking interface, its JDBC implementation validates inputs and writes prepared statements. Transfers use one database transaction so the sender debit, receiver credit, and paired transaction records succeed or roll back together.”

## Start it before presenting

From the repository root, start the shared local MySQL service.

```powershell
docker compose --env-file .\database-labs\.env.local -f .\database-labs\compose.yaml up -d
```

Create the banking database schema and grant.

```powershell
.\Project1\database\setup-local.ps1
```

From `Project1`, copy and edit the local connection settings if the environment variables are not already set.

```powershell
Copy-Item .\config\db.properties.example .\config\db.properties
```

Build, run the unit checks, and create the coverage report.

```powershell
mvn clean verify
```

Open `target/site/jacoco/index.html` to show the JaCoCo report. Start the console from the same folder.

```powershell
mvn exec:java
```

The database keeps its data between runs. Use new demo email addresses if previous demo records already exist. Do not put database passwords on the projected screen.

## Live walkthrough

Create two customers with names such as **Priya Sharma** and **Alex Morgan**. Use unique email addresses and valid phone numbers. The application prints each generated customer ID.

Create a Savings account for each customer. Keep the generated account numbers visible or note them privately for the next steps.

Deposit **$1,000.00** into Priya's account and **$250.00** into Alex's account. Transfer **$125.00** from Priya to Alex.

Show the resulting balances. Priya has **$875.00** and Alex has **$375.00**. Open transaction history for both accounts. The sender has a `TRANSFER_OUT` row and the receiver has a `TRANSFER_IN` row with the same reference.

Demonstrate input validation by entering a malformed amount such as `1e3`, a phone number with letters, or a name containing `<script>`. The prompt rejects the value and asks again. Then enter a valid value to continue. This is a validation demonstration, not a database attack attempt.

## Explain the design

- `Main` owns the text menu and uses `InputUtility` to read validated values.
- `BankOperations` is the interface used by the menu. `BankingOperations` implements it.
- `DBConnection` reads local connection settings and creates JDBC connections.
- `Customer`, `Account`, and `Transaction` are the domain records. The SQL schema links one customer to many accounts and one account to many transactions.
- `AccountType` and `TransactionType` constrain the values used for account and transaction types.
- `BigDecimal` and MySQL `DECIMAL(12,2)` keep money out of floating-point arithmetic.
- Prepared statements keep user values separate from SQL text. Transfer locks the two account rows in account-number order, updates both balances, inserts both history rows, and commits. An error triggers rollback.

## What input validation checks

Names are Unicode-normalized and limited to letters and common punctuation. Email addresses are lowercased, checked for one separator, and validated against local-part and domain rules. Phone punctuation is removed before storing the digits. IDs use positive digit-only numbers. Amounts reject signs, commas, exponents, and more than two decimal places.

Validation runs when the console reads a value and again at the banking service boundary. Prepared statements remain important because validation alone is not a SQL injection defense.

## Likely questions

**Why use an interface?** It separates the menu from the JDBC implementation and makes the operation boundary clear.

**How does a transfer stay consistent?** The app opens a transaction, locks both accounts, writes both balance changes and both history rows, then commits. An exception rolls back the changes.

**Why use `BigDecimal`?** Decimal currency values should not use binary floating-point rounding.

**What does JaCoCo show?** It reports which code ran during automated checks. The build requires 100% line and branch coverage for every production class. This does not prove the application is correct in every real database or runtime environment.

**What is outside the project scope?** The application has no sign-in, customer authorization, web API, or production banking controls. It is a local educational console demo. Savings and Current accounts currently share the same behavior.

## Before the demo

- Confirm MySQL is healthy and the banking schema exists.
- Confirm Maven resolves the MySQL driver and tests.
- Confirm the connection file or environment variables point to the local database.
- Keep two new customer emails ready.
- Note the two generated account numbers during the demo.
- Keep the JaCoCo report open in another window.
