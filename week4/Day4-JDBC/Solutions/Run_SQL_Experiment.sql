USE testdb;
ANALYZE TABLE Users;

SELECT 'Checkpoint A row count' AS section;
SELECT COUNT(*) AS user_count FROM Users;
SHOW INDEX FROM Users;
SHOW CREATE TABLE Users;

SELECT 'Checkpoint B unindexed equality lookup' AS section;
EXPLAIN SELECT * FROM Users WHERE lastname = 'Last150000';
SELECT * FROM Users WHERE lastname = 'Last150000';

SELECT 'Checkpoint C add last-name index' AS section;
CREATE INDEX idx_lastname ON Users(lastname);
ANALYZE TABLE Users;
EXPLAIN SELECT id, email, firstname, lastname FROM Users WHERE lastname = 'Last150000';
EXPLAIN SELECT * FROM Users WHERE LOWER(lastname) = 'last150000';
EXPLAIN SELECT * FROM Users WHERE lastname LIKE '%150000';
EXPLAIN SELECT * FROM Users WHERE lastname LIKE 'Last15%';
EXPLAIN SELECT * FROM Users WHERE lastname = 'Last150000' OR email = 'user150000@test.com';

SELECT 'Checkpoint D3 deep-page comparison' AS section;
EXPLAIN ANALYZE SELECT id, email, firstname, lastname FROM Users ORDER BY id LIMIT 20 OFFSET 80000;
EXPLAIN ANALYZE SELECT id, email, firstname, lastname FROM Users WHERE id > 179999 ORDER BY id LIMIT 20;
