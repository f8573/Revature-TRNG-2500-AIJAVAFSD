USE testdb;

CREATE TABLE IF NOT EXISTS Users (
    id BIGINT NOT NULL,
    email VARCHAR(255) NOT NULL,
    firstname VARCHAR(100) NOT NULL,
    lastname VARCHAR(100) NOT NULL,
    PRIMARY KEY (id)
);

SET SESSION cte_max_recursion_depth = 200000;
INSERT INTO Users (id, email, firstname, lastname)
WITH RECURSIVE seq(n) AS (
    SELECT 100000
    UNION ALL SELECT n + 1 FROM seq WHERE n < 199999
)
SELECT n, CONCAT('user', n, '@test.com'), CONCAT('First', n), CONCAT('Last', n)
FROM seq;
