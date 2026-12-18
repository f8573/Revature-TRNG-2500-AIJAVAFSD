# Banking Management System

A Java 8 console application using JDBC, Maven, and MySQL. It supports customer and account creation, customer lookup, deposits, withdrawals, balance checks, transfers, transaction history, and transaction totals.

The project keeps the assignment's direct JDBC structure. `Main` handles the menu, `BankOperations` defines the banking operations, and `BankingOperations` implements them with parameterized JDBC statements. Money uses `BigDecimal`. Transfers lock both accounts and commit or roll back the balance changes and history rows together.

## Requirements

- JDK 8 or newer
- Apache Maven 3.6 or newer
- Docker Desktop with the repository's local database environment configured

## Configure the database

From the repository root, start the local MySQL service.

```powershell
docker compose --env-file .\database-labs\.env.local -f .\database-labs\compose.yaml up -d
```

Create the banking schema and local database grant.

```powershell
.\Project1\database\setup-local.ps1
```

Copy the example connection file and fill in the local database username and password.

```powershell
Copy-Item .\Project1\config\db.properties.example .\Project1\config\db.properties
```

The environment variables `BANKING_DB_URL`, `BANKING_DB_USER`, and `BANKING_DB_PASSWORD` override the properties file. Keep the real credentials out of Git.

## Build, run, and coverage

From this folder, compile the application with Maven.

```powershell
mvn clean compile
```

Run the automated unit checks and create the JaCoCo report.

```powershell
mvn clean verify
```

The report is written to `target/site/jacoco/index.html`. The build requires 100% line and branch coverage for every production class. JDBC behavior is tested with mocked connections, so no live database is needed for the automated checks.

Start the console app after the local MySQL schema and connection settings are ready.

```powershell
mvn exec:java
```

The PowerShell runner also uses Maven.

```powershell
.\run.ps1 -CompileOnly
.\run.ps1
```

## Input checks

Customer names are Unicode-normalized, whitespace-collapsed, length-limited, and limited to letters with common name punctuation. Email addresses are normalized and checked for valid local and domain parts. Phone numbers allow common punctuation but store only 7 to 15 digits. Numeric prompts accept digits only. Money accepts positive decimal amounts with at most two places within the database limit.

The console and `BankingOperations` apply the same customer-field validation. Database reads and writes use prepared statements. Transfers update both balances and write both history rows in one database transaction.

## Presentation materials

- [Live demo guide](DEMO_GUIDE.md)
- [PowerPoint presentation](Banking-Management-System-Presentation.pptx)
- [UML class diagram](Banking-System-UML.svg)
- [PlantUML source](Banking-System-UML.puml)

Savings and Current accounts share the assignment's supplied balance rules. The application is an educational, single-operator console project. It does not implement customer authentication or online banking access.
