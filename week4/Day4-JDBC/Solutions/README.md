# JDBC SQL Optimization Lab Solution

This folder supplies a standalone Java 8 harness because the repository does not include the starter `JavaUtil.java` or `TestJDBC.java` files referenced in the lab. It implements last-name search, transactional batch insert, offset paging, and keyset paging with prepared statements.

## Start the local MySQL database

The repository's `database-labs` Compose stack creates an isolated MySQL 8.4 database on `127.0.0.1:3307`, including the 100,000-row `Users` fixture for this lab. Start it from that folder with:

```powershell
docker compose --env-file .env.local up -d
```

The ignored local `.env.local` file is already configured in this workspace. Do not copy it into a public repository.

## Configure the JDBC connection

MySQL Connector/J 26.10.0 is downloaded to the ignored `lib` folder. The `run-lab.ps1` script reads the local credentials, compiles the Java files, and opens the menu:

```powershell
Set-Location 'week4/Day4-JDBC/Solutions'
./run-lab.ps1
```

Run the measured D1–D3 comparisons and print actual timings with:

```powershell
./run-lab.ps1 -Benchmark
```

The connection URL is `jdbc:mysql://127.0.0.1:3307/testdb`. Option 8 has separate modes with `rewriteBatchedStatements` disabled or enabled.

If you prefer to compile manually:

```powershell
javac -cp ".;lib/mysql-connector-j-26.10.0.jar" UserDTO.java JavaUtil.java TestJDBC.java
java -cp ".;lib/mysql-connector-j-26.10.0.jar" TestJDBC
```

`TestJDBC.java` is a small menu for options 7–9, not a replacement for any earlier menu options from a starter project.

## Plan expectations

- Equality on indexed `lastname` can use `idx_lastname` with a `ref` access path.
- Wrapping the column in `LOWER()` and a leading wildcard usually prevent a normal B-tree lookup.
- A prefix pattern such as `LIKE 'Last15%'` can use a range scan.
- The `OR` query also filters on unindexed `email`, so the optimizer may choose a table scan.
- Keyset paging seeks from an indexed `id`, while a deep offset must step past preceding rows.

For the supplied IDs 100000–199999, the assignment's example `LIMIT 20 OFFSET 80000` begins at ID 180000. The equivalent keyset predicate is `id > 179999`; the prompt's `id > 180000` skips that first row.

The actual MySQL timings, query plans, and tested keyset-boundary correction are recorded in `Lab_Report_Template.md`, `timing-run.txt`, `sql-plan-output.txt`, and `keyset-correction.txt`. The only remaining proof requested by the worksheet is the three screenshots listed in the report.
