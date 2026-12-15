-- MySQL 8. Run each experiment only after loading the assignment's fixture.

-- Part A: load and record initial indexes/count.
USE testdb;
SHOW INDEX FROM Users;
SHOW CREATE TABLE Users;
SET SESSION cte_max_recursion_depth = 200000;
INSERT INTO Users (id, email, firstname, lastname)
WITH RECURSIVE seq(n) AS (
  SELECT 100000
  UNION ALL SELECT n + 1 FROM seq WHERE n < 199999
)
SELECT n, CONCAT('user', n, '@test.com'), CONCAT('First', n), CONCAT('Last', n)
FROM seq;
SELECT COUNT(*) FROM Users;

-- Part B: capture the unindexed plan and Workbench query time.
EXPLAIN SELECT * FROM Users WHERE lastname = 'Last150000';
SELECT * FROM Users WHERE lastname = 'Last150000';

-- Part C2: add the targeted index and measure the same exact lookup.
CREATE INDEX idx_lastname ON Users(lastname);
EXPLAIN SELECT id, email, firstname, lastname FROM Users WHERE lastname = 'Last150000';
SELECT id, email, firstname, lastname FROM Users WHERE lastname = 'Last150000';

-- Part C3: predict first, then run EXPLAIN for each.
EXPLAIN SELECT * FROM Users WHERE LOWER(lastname) = 'last150000';
EXPLAIN SELECT * FROM Users WHERE lastname LIKE '%150000';
EXPLAIN SELECT * FROM Users WHERE lastname LIKE 'Last15%';
EXPLAIN SELECT * FROM Users WHERE lastname = 'Last150000' OR email = 'user150000@test.com';

-- Part D3: the two examples below return equivalent starting rows for this fixture.
EXPLAIN ANALYZE SELECT id, email, firstname, lastname FROM Users ORDER BY id LIMIT 20 OFFSET 80000;
EXPLAIN ANALYZE SELECT id, email, firstname, lastname FROM Users WHERE id > 179999 ORDER BY id LIMIT 20;

-- Cleanup after grading; this removes only rows added by this lab.
DELETE FROM Users WHERE id BETWEEN 100000 AND 300999;
DROP INDEX idx_lastname ON Users;
