# AI-Assisted SQL Optimization Lab Report

**Name:** Ashu Jauhari  
**Database:** MySQL 8.4.13  
**Table:** `testdb.Users`

> Executed locally against a fresh Docker MySQL 8.4.13 instance on Windows/JDK 17. The fixture contained IDs 100000–199999 (100,000 rows). SQL plans and execution output are in `sql-plan-output.txt`; measured Java timings are in `timing-run.txt`. Timing values are observations from this machine, not universal benchmarks.

## Checkpoint A — fixture and indexes

| Item | Actual result |
|---|---|
| `SHOW INDEX FROM Users` | Initially only `PRIMARY (id)`; no last-name or email index |
| Row count after fixture load | `100000` |

## Checkpoint B — unindexed lookup

Query: `SELECT * FROM Users WHERE lastname = 'Last150000'`

| type | key | rows | elapsed time (ms) |
|---|---|---:|---:|
| `ALL` | `NULL` | `99844` estimated | `45` mean of 5 JDBC calls |

The lookup is slow because the plan scans the full table (`type=ALL`) to find one matching row; the actual result count is 1.

## Checkpoint C — index and query-shape comparison

| Query | Prediction | type | key | rows | elapsed time (ms) | Explanation |
|---|---|---|---:|---:|---:|---|
| Exact last name after `idx_lastname` | `ref` lookup | `ref` | `idx_lastname` | `1` estimated | `17` mean of 5 JDBC calls | One matching row found using the last-name index. |
| `LOWER(lastname) = ...` | Normal index likely not usable | `ALL` | `NULL` | `99844` estimated | Not timed separately | Applying `LOWER()` to the column prevents this ordinary index lookup. |
| `lastname LIKE '%150000'` | Leading wildcard likely prevents range lookup | `ALL` | `NULL` | `99844` estimated | Not timed separately | The pattern begins with a wildcard, so MySQL scans the table. |
| `lastname LIKE 'Last15%'` | Prefix range can use index | `range` | `idx_lastname` | `18714` estimated | Not timed separately | The prefix permits an index range scan; the row count is the optimizer estimate. |
| `lastname = ... OR email = ...` | Email has no index, so optimizer may scan | `ALL` | `NULL` | `99844` estimated | Not timed separately | Because one OR branch uses an unindexed column, MySQL chose a table scan. |

## Checkpoint D — JDBC timings

| Test | Before (ms) | After (ms) | Change that made the difference |
|---|---:|---:|---|
| D1 search, no index vs index | `45` mean of 5 | `17` mean of 5 | Added `idx_lastname`; the equality lookup changed from table scan to `ref` access. |
| D2 one-by-one vs batch | `29047` | `1073` | Reused one connection and sent inserts as a transaction batch. |
| D2 batch vs batch with `rewriteBatchedStatements` | `1073` | `82` | Enabled Connector/J batch rewriting. |
| D3 offset vs keyset at page 4000, 20 rows | `26` mean of 7 | `12` mean of 7 | Used the indexed last-seen ID to avoid stepping through earlier rows. Both methods returned IDs 179980–179999. |

The biggest improvement came from: replacing 1,000 separate connections with a single transactional batch (29,047 ms to 1,073 ms); driver batch rewriting reduced it further to 82 ms.

`EXPLAIN ANALYZE` for the assignment's `OFFSET 80000` query took 16.6 ms and read 80,020 rows. Its equivalent keyset query took about 0.06 ms and returned the same 20 rows.

## AI use log

Record each prompt and the actual answer from the assistant you used. The assignment asks for the real `SHOW CREATE TABLE`, `EXPLAIN`, and timing output; redact credentials and personal data before sharing them.

| Prompt | AI answer | What I accepted, changed, or rejected | Evidence |
|---|---|---|---|
| “For IDs 100000–199999, convert `SELECT id, email, firstname, lastname FROM Users ORDER BY id LIMIT 20 OFFSET 80000` to keyset pagination. Use `WHERE id > 180000` as the cursor.” | ChatGPT in Codex suggested `WHERE id > 180000 ORDER BY id LIMIT 20`. | Rejected the cursor boundary after checking the actual first row. Offset starts at ID 180000, but `id > 180000` starts at 180001 and skips that row. The correct cursor predicate is `id > 179999`. | `keyset-correction.txt`; both `EXPLAIN ANALYZE` plans in `sql-plan-output.txt`. |

## Part E — AI suggestion review

Record one real suggestion that proved wrong, unnecessary, unsafe, or incompatible with MySQL. Paste the suggestion, the MySQL error or plan that disproves it, and the corrected approach. Do not claim a suggestion was tested until you have run it.

| AI suggestion | Evidence from MySQL | Decision and correction |
|---|---|---|
| Use `id > 180000` for the page equivalent to `LIMIT 20 OFFSET 80000`. | Actual first-row query results: OFFSET returned `180000`; suggested predicate returned `180001`; corrected predicate returned `180000`. | Use `id > 179999` for this fixture. The cursor must be the ID immediately before the page's first row. |

## Screenshots to capture

1. `SHOW INDEX` and the row count for Checkpoint A.
2. The relevant `EXPLAIN`/`EXPLAIN ANALYZE` plans for Checkpoints B and C.
3. The Java menu output and timing table for Checkpoint D.
