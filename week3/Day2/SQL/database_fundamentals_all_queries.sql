-- =====================================================================
--  Database Fundamentals & SQL with MySQL 8  —  all queries from the deck
--  Database: wipro
--  Table names keep their exact case (Employees, not employees), because
--  MySQL on Linux treats table names as case-sensitive.
--
--  Runs top to bottom in MySQL Workbench or the mysql client.
--  Statements that are meant to FAIL (to show an error) are commented
--  out and marked "EXPECTED ERROR". Demos that change data are wrapped
--  in START TRANSACTION ... ROLLBACK so the sample data stays the same
--  for later modules.
--
--  !! The RESET block drops and recreates the course tables in `wipro`.
--  !! Skip it if `wipro` holds data you want to keep.
-- =====================================================================

CREATE DATABASE IF NOT EXISTS wipro;
USE wipro;
SET SQL_SAFE_UPDATES = 0;   -- allow UPDATE/DELETE without a key (turned back on at the end)

-- ---------------------------------------------------------------------
-- RESET (makes the script re-runnable)
-- ---------------------------------------------------------------------
DROP VIEW IF EXISTS vw_EmployeeDept;
DROP VIEW IF EXISTS vw_HighEarners;
DROP PROCEDURE IF EXISTS sp_DeptRaise;
DROP FUNCTION IF EXISTS fn_SalaryBand;
DROP TABLE IF EXISTS EmployeeProject, Project, SalaryAudit, Employee,
                     OrderDetails, Orders, Department, Contractor,
                     Customers, HighEarners, Ticket, DropDemo, Staff, Employees;


-- =====================================================================
-- MODULE 01 · DATABASE FUNDAMENTALS
-- =====================================================================

-- Schema (slide 8)
CREATE TABLE Employees (
    EmployeeID   INT PRIMARY KEY,
    FirstName    VARCHAR(50),
    LastName     VARCHAR(50),
    Salary       DECIMAL(10, 2),
    HireDate     DATE,
    DepartmentID INT
);
DESC Employees;              -- view the schema

-- Sample data: the 13 rows used throughout the deck
-- (these are also the INSERT forms taught in Module 6, slide 27)

-- 1 · all columns, in table order
INSERT INTO Employees
VALUES (3, 'Gini', 'Farera', 45560, '2023-01-01', 20);

-- 2 · column list in any order
INSERT INTO Employees (EmployeeID, LastName, Salary, HireDate, DepartmentID, FirstName)
VALUES (4, 'Williams', 70000.00, '2024-04-05', 4, 'Michael');

-- 3 · fewer columns (LastName becomes NULL)
INSERT INTO Employees (EmployeeID, Salary, HireDate, DepartmentID, FirstName)
VALUES (5, 70000.00, '2024-04-05', 20, 'Mike');

-- 4 · several rows in one statement
INSERT INTO Employees VALUES
  (6,  'Sarah',  'Brown',    53000.00, '2024-05-25', 5),
  (7,  'Laura',  'Davis',    51000.00, '2024-07-10', 3),
  (8,  'Robert', 'Miller',   45000.00, '2024-08-01', 1),
  (11, 'Nina',   'Anderson', 60000.00, '2024-10-05', 3),
  (13, 'Sophia', 'Martinez', 49000.00, '2024-01-30', 6),
  (14, 'John',   'Brown',    53000.00, '2024-02-25', 3),
  (16, 'Liam',   'Harris',   75000.00, '2024-04-25', 5),
  (17, 'Olivia', 'Clark',    52000.00, '2024-05-15', 2),
  (18, 'Ethan',  'Adams',    47000.00, '2024-06-30', 6);

-- employee with no department
INSERT INTO Employees (EmployeeID, FirstName, LastName, Salary, HireDate)
VALUES (19, 'Ethan', 'Adams', 47000.00, '2024-06-30');

-- Tables, rows and columns (slide 7)
SELECT * FROM Employees;
SELECT firstName, lastName FROM Employees;


-- =====================================================================
-- MODULE 02 · KEYS AND CONSTRAINTS
-- =====================================================================

-- Primary key and foreign key (slide 11)
CREATE TABLE Department (
    DepartmentID   INT AUTO_INCREMENT PRIMARY KEY,
    DepartmentName VARCHAR(100) NOT NULL,
    Location       VARCHAR(100)
);
INSERT INTO Department (DepartmentName, Location) VALUES ('HR', 'Hydrabad');

CREATE TABLE Employee (
    EmployeeID   INT AUTO_INCREMENT PRIMARY KEY,
    FirstName    VARCHAR(50) NOT NULL,
    LastName     VARCHAR(50) NOT NULL,
    Salary       DECIMAL(10, 2),
    HireDate     DATE,
    DepartmentID INT,
    FOREIGN KEY (DepartmentID)
        REFERENCES Department(DepartmentID)
        ON DELETE SET NULL ON UPDATE CASCADE
);

-- EXPECTED ERROR 1452: there is no department 99
-- INSERT INTO Employee (FirstName, LastName, DepartmentID) VALUES ('Asha', 'Rao', 99);

-- CHECK, DEFAULT, NOT NULL, UNIQUE (slide 12)
CREATE TABLE Contractor (
  ContractorID INT AUTO_INCREMENT PRIMARY KEY,
  FirstName    VARCHAR(50)  NOT NULL,
  LastName     VARCHAR(50)  NOT NULL,
  Email        VARCHAR(100) UNIQUE,
  PhoneNumber  VARCHAR(20),
  StartDate    DATE NOT NULL,
  EndDate      DATE,
  Project      VARCHAR(100),
  Status       VARCHAR(10) DEFAULT 'Active',
  CHECK (Status IN ('Active', 'Inactive')),
  CHECK (EndDate IS NULL OR EndDate >= StartDate)
);

INSERT INTO Contractor (FirstName, LastName, Email, PhoneNumber, StartDate, EndDate, Project, Status)
VALUES
    ('Alice', 'Smith',   'alice.smith@example.com', '555-5678', '2024-02-01', NULL,         'App Development',    'Active'),
    ('Bob',   'Johnson', 'bob.johnson@example.com', '555-8765', '2024-03-01', '2024-06-01', 'Database Migration', 'Inactive'),
    ('Eve',   'Davis',   'eve.davis@example.com',   '555-4321', '2024-01-10', NULL,         'SEO Optimization',   'Active');

-- add a rule to an existing table
ALTER TABLE Employee
  ADD CONSTRAINT chk_salary CHECK (Salary > 0);

-- Referential integrity: ON DELETE / ON UPDATE (slide 13)
-- Employee was created with ON DELETE SET NULL, ON UPDATE CASCADE.
-- Demo inside a transaction, then rolled back so HR stays as ID 1.
START TRANSACTION;
UPDATE Department SET DepartmentID = 10 WHERE DepartmentID = 1;
-- every Employee in department 1 now shows DepartmentID = 10
DELETE FROM Department WHERE DepartmentID = 10;
-- those employees keep their rows; DepartmentID becomes NULL
ROLLBACK;
-- ROLLBACK does not reset AUTO_INCREMENT (it jumped to 11); put it back so IT = 2, Finance = 3
ALTER TABLE Department AUTO_INCREMENT = 2;

-- Orders / OrderDetails (also used in Modules 11 and 13)
CREATE TABLE Orders (
    OrderID   INT AUTO_INCREMENT PRIMARY KEY,
    OrderDate DATE
);
CREATE TABLE OrderDetails (
    OrderDetailID INT AUTO_INCREMENT PRIMARY KEY,
    OrderID       INT,
    ProductName   VARCHAR(100),
    Quantity      INT,
    Price         DECIMAL(10, 2),
    CONSTRAINT fk_orderdetails_order FOREIGN KEY (OrderID) REFERENCES Orders(OrderID)
);

-- OrderDetails: delete an order and its lines together (drop the old FK first)
ALTER TABLE OrderDetails DROP FOREIGN KEY fk_orderdetails_order;
ALTER TABLE OrderDetails ADD CONSTRAINT fk_order FOREIGN KEY (OrderID)
    REFERENCES Orders(OrderID) ON DELETE CASCADE;


-- =====================================================================
-- MODULE 03 · DATABASE DESIGN AND MODELING
-- =====================================================================

-- Implementing many-to-many: Employee <-> Project (slide 17)
CREATE TABLE Project (
  ProjectID   INT AUTO_INCREMENT PRIMARY KEY,
  ProjectName VARCHAR(100) NOT NULL,
  StartDate   DATE
);

CREATE TABLE EmployeeProject (              -- junction table
  EmployeeID INT,
  ProjectID  INT,
  Role       VARCHAR(50) DEFAULT 'Developer',
  PRIMARY KEY (EmployeeID, ProjectID),      -- composite key
  FOREIGN KEY (EmployeeID)
    REFERENCES Employee(EmployeeID) ON DELETE CASCADE,
  FOREIGN KEY (ProjectID)
    REFERENCES Project(ProjectID) ON DELETE CASCADE
);


-- =====================================================================
-- MODULE 04 · SQL SUBLANGUAGES  (one example of each, slide 21)
-- =====================================================================
-- DDL: ALTER TABLE Employees ADD COLUMN Email VARCHAR(100);   (run in Module 5)
-- DML: INSERT INTO Employees VALUES (3, 'Gini', ...);         (run in Module 1)
-- DQL:
SELECT firstName, lastName FROM Employees;
-- DCL: GRANT SELECT ON wipro.Employees TO 'wiprouser1';       (run in Module 12)
-- TCL: ROLLBACK TO SAVEPOINT s1;                              (run in Module 13)


-- =====================================================================
-- MODULE 05 · DDL – DATA DEFINITION LANGUAGE
-- =====================================================================

-- CREATE, SHOW and DESCRIBE (slide 23)
CREATE DATABASE IF NOT EXISTS wipro;
USE wipro;
SHOW DATABASES;
SHOW TABLES;
DESC Employees;              -- = DESCRIBE Employees
SHOW CREATE TABLE Employees;

-- ALTER TABLE: add, modify, change, drop, rename (slide 24)
ALTER TABLE Employees
    ADD COLUMN Email VARCHAR(100);
ALTER TABLE Employees
    ADD COLUMN Phone VARCHAR(20) AFTER LastName;
ALTER TABLE Employees
    MODIFY COLUMN FirstName VARCHAR(80) NOT NULL;
ALTER TABLE Employees
    CHANGE COLUMN Phone PhoneNo VARCHAR(20);
ALTER TABLE Employees
    DROP COLUMN Email;
ALTER TABLE Employees
    DROP COLUMN PhoneNo;     -- tidy up so Employees has its 6 columns again

RENAME TABLE Employees TO Staff;
ALTER TABLE Staff RENAME TO Employees;

-- EXPECTED ERROR: Mike (ID 5) has a NULL LastName
-- ALTER TABLE Employees MODIFY COLUMN LastName VARCHAR(50) NOT NULL;

-- DROP vs TRUNCATE vs DELETE (slide 25) — on a scratch table
CREATE TABLE DropDemo AS SELECT * FROM Employees;
DELETE FROM DropDemo WHERE DepartmentID IS NULL;   -- DML: some rows, can roll back
TRUNCATE TABLE DropDemo;                           -- DDL: all rows, keeps structure
DROP TABLE IF EXISTS DropDemo;                     -- DDL: structure and data


-- =====================================================================
-- MODULE 06 · DML – DATA MANIPULATION LANGUAGE
-- =====================================================================
-- The four INSERT forms (slide 27) loaded the sample data in Module 1.

-- INSERT INTO ... SELECT (slide 28): copy practice rows into the FK table
INSERT INTO Employee (FirstName, LastName, Salary, HireDate, DepartmentID)
SELECT FirstName, LastName, Salary, HireDate, NULL
FROM Employees
WHERE LastName IS NOT NULL;          -- skips Mike (NULL LastName breaks NOT NULL)

CREATE TABLE HighEarners LIKE Employees;
INSERT INTO HighEarners
SELECT * FROM Employees WHERE Salary > 60000;

-- AUTO_INCREMENT (slide 28) — HR (ID 1) was inserted in Module 2
SELECT LAST_INSERT_ID();
INSERT INTO Department (DepartmentName, Location)
VALUES ('IT', 'Bengaluru'), ('Finance', 'Pune');   -- IDs 2 and 3
SELECT * FROM Department;

-- UPDATE and DELETE safely (slide 29) — demo, then ROLLBACK
START TRANSACTION;

-- Class script, line 138 — DON'T: = Salary × 71, a 7,000% raise!
-- UPDATE Employees SET Salary = Salary + Salary * 0.70 * 100;

-- Intended: a 10% raise for department 3
UPDATE Employees
SET Salary = Salary * 1.10
WHERE DepartmentID = 3;

DELETE FROM Employees WHERE EmployeeID = 19;
DELETE FROM Employees WHERE DepartmentID IS NULL;

-- UPSERT (slide 30)
-- EmployeeID 4 already exists -> update it instead of failing with Error 1062
INSERT INTO Employees (EmployeeID, FirstName, LastName, Salary, HireDate, DepartmentID)
VALUES (4, 'Michael', 'Williams', 75000, '2024-04-05', 4)
ON DUPLICATE KEY UPDATE
    Salary       = VALUES(Salary),
    DepartmentID = VALUES(DepartmentID);

-- MySQL 8.0.19+: a row alias replaces the deprecated VALUES()
INSERT INTO Employees VALUES (20, 'Asha', 'Rao', 58000, '2024-11-01', 3) AS new
ON DUPLICATE KEY UPDATE Salary = new.Salary;

-- Alternatives
INSERT IGNORE INTO Employees VALUES (20, 'Asha', 'Rao', 58000, '2024-11-01', 3);  -- skipped, warning only
REPLACE INTO Employees VALUES (20, 'Asha', 'Rao', 59000, '2024-11-01', 3);        -- delete + insert

ROLLBACK;   -- sample data back to the original 13 rows


-- =====================================================================
-- MODULE 07 · SQL JOINS
-- =====================================================================

-- Table aliases (slide 32)
SELECT e.EmployeeID, e.FirstName, d.DepartmentName
FROM Employees AS e                       -- e and d are table aliases
JOIN Department AS d ON e.DepartmentID = d.DepartmentID;

-- INNER, LEFT, RIGHT (slide 33)
SELECT e.FirstName, d.DepartmentName
FROM Employees e
INNER JOIN Department d ON e.DepartmentID = d.DepartmentID;

SELECT e.FirstName, d.DepartmentName
FROM Employees e
LEFT JOIN Department d ON e.DepartmentID = d.DepartmentID;

SELECT e.FirstName, d.DepartmentName
FROM Employee e
RIGHT JOIN Department d ON e.DepartmentID = d.DepartmentID;

-- FULL OUTER JOIN = LEFT UNION RIGHT (slide 34)
SELECT e.EmployeeID, e.FirstName, d.DepartmentName
FROM Employees e
LEFT JOIN Department d ON e.DepartmentID = d.DepartmentID
UNION
SELECT e.EmployeeID, e.FirstName, d.DepartmentName
FROM Employees e
RIGHT JOIN Department d ON e.DepartmentID = d.DepartmentID;

-- CROSS JOIN: every combination (13 × 3 = 39 rows)
SELECT e.FirstName, d.DepartmentName
FROM Employees e
CROSS JOIN Department d;

-- Self join (slide 35) — add managers first
ALTER TABLE Employees ADD ManagerID INT;
UPDATE Employees SET ManagerID = 16 WHERE EmployeeID IN (4, 6, 11);
UPDATE Employees SET ManagerID = 4  WHERE EmployeeID IN (3, 5);
UPDATE Employees SET ManagerID = 11 WHERE EmployeeID IN (7, 14);
UPDATE Employees SET ManagerID = 6  WHERE EmployeeID IN (8, 13, 17, 18, 19);

SELECT e.FirstName AS Employee,
       m.FirstName AS Manager
FROM Employees e
LEFT JOIN Employees m ON e.ManagerID = m.EmployeeID;

-- Theta join: who earns more than Robert?
SELECT a.FirstName, a.Salary
FROM Employees a
JOIN Employees b ON a.Salary > b.Salary
WHERE b.FirstName = 'Robert';

-- Equi join
SELECT e.FirstName, d.DepartmentName
FROM Employees e, Department d
WHERE e.DepartmentID = d.DepartmentID;

-- Natural join (matches every same-named column — risky)
SELECT FirstName, DepartmentName
FROM Employees
NATURAL JOIN Department;

-- Joining multiple tables (slide 36) — returns rows after Case 12 adds projects
SELECT e.FirstName, e.LastName,
       d.DepartmentName,
       p.ProjectName,
       ep.Role
FROM Employee e
JOIN Department d       ON e.DepartmentID = d.DepartmentID
JOIN EmployeeProject ep ON ep.EmployeeID  = e.EmployeeID
JOIN Project p          ON p.ProjectID    = ep.ProjectID
ORDER BY d.DepartmentName, e.LastName;


-- =====================================================================
-- MODULE 08 · ADVANCED SQL QUERIES
-- =====================================================================

-- WHERE operators from the class script
SELECT firstName, salary FROM Employees WHERE DepartmentID = 10;
SELECT * FROM Employees WHERE Salary <> 45560;
SELECT * FROM Employees WHERE Salary > 45560;
SELECT * FROM Employees WHERE HireDate > '2024-01-01';
SELECT * FROM Employees WHERE Salary BETWEEN 50000 AND 70000;
SELECT * FROM Employees WHERE DepartmentID IN (1, 2, 4);
SELECT * FROM Employees WHERE LastName LIKE 'Fa%';
SELECT * FROM Employees WHERE LastName NOT LIKE 'Fa%';
SELECT * FROM Employees WHERE DepartmentID IS NULL;
SELECT * FROM Employees WHERE DepartmentID IS NOT NULL;
SELECT * FROM Employees WHERE Salary > 50000 AND DepartmentID = 10;
SELECT * FROM Employees WHERE DepartmentID = 1 OR DepartmentID = 2;
SELECT * FROM Employees WHERE NOT (DepartmentID = 5);
SELECT * FROM Employees ORDER BY Salary DESC;
SELECT * FROM Employees ORDER BY Salary ASC;

-- Aggregates, GROUP BY, HAVING, ORDER BY (slide 38)
SELECT DepartmentID,
       COUNT(*)              AS Headcount,
       SUM(Salary)           AS Payroll,
       ROUND(AVG(Salary), 2) AS AvgSalary,
       MIN(Salary)           AS MinSalary,
       MAX(Salary)           AS MaxSalary
FROM Employees
WHERE DepartmentID IS NOT NULL     -- filters rows
GROUP BY DepartmentID
HAVING COUNT(*) >= 2               -- filters groups
ORDER BY Payroll DESC;

-- DISTINCT, LIMIT / OFFSET (slide 39)
SELECT DISTINCT DepartmentID
FROM Employees
ORDER BY DepartmentID;

SELECT EmployeeID, FirstName, LastName
FROM Employees
ORDER BY EmployeeID
LIMIT 5 OFFSET 3;                  -- IDs 6, 7, 8, 11, 13

-- CASE (slide 39)
SELECT EmployeeID, FirstName, Salary,
  CASE
    WHEN Salary < 50000 THEN 'Low'
    WHEN Salary < 70000 THEN 'Medium'
    ELSE 'High'
  END AS SalaryBracket
FROM Employees;

-- simple CASE: exact values only
SELECT EmployeeID, FirstName, LastName, Salary,
    CASE Salary
        WHEN 50000 THEN 'Mid-level'
        WHEN 60000 THEN 'Senior'
        WHEN 70000 THEN 'Lead'
        ELSE 'Other'
    END AS SalaryCategory
FROM Employees;

-- UNION vs UNION ALL (slide 40)
SELECT FirstName, LastName, 'Employee' AS Source
FROM Employees
UNION
SELECT FirstName, LastName, 'Contractor'
FROM Contractor
ORDER BY LastName;

SELECT FirstName FROM Employees
UNION ALL
SELECT FirstName FROM Contractor;

-- MySQL 8.0.31+: INTERSECT / EXCEPT
SELECT FirstName FROM Employees
INTERSECT
SELECT FirstName FROM Contractor;

-- Subqueries (slide 41)
-- scalar: above company average (~55,196.92) -> Michael, Mike, Nina, Liam
SELECT FirstName, Salary
FROM Employees
WHERE Salary > (SELECT AVG(Salary) FROM Employees);

-- nested: everyone in the top earner's department -> Sarah, Liam
SELECT FirstName, DepartmentID
FROM Employees
WHERE DepartmentID = (
  SELECT DepartmentID
  FROM Employees
  WHERE Salary = (SELECT MAX(Salary) FROM Employees)
);

-- derived table in FROM
SELECT d.DepartmentID, d.AvgSal
FROM (
  SELECT DepartmentID, AVG(Salary) AS AvgSal
  FROM Employees
  GROUP BY DepartmentID
) AS d
WHERE d.AvgSal > 55000;

-- Correlated subquery, EXISTS, IN (slide 42)
SELECT e.FirstName, e.DepartmentID, e.Salary
FROM Employees e
WHERE e.Salary > (
    SELECT AVG(i.Salary)
    FROM Employees i
    WHERE i.DepartmentID = e.DepartmentID);

-- departments that have employees
SELECT d.DepartmentID, d.DepartmentName
FROM Department d
WHERE EXISTS (SELECT 1 FROM Employees e
              WHERE e.DepartmentID = d.DepartmentID);

-- departments with none
SELECT d.DepartmentID, d.DepartmentName
FROM Department d
WHERE NOT EXISTS (SELECT 1 FROM Employees e
                  WHERE e.DepartmentID = d.DepartmentID);

-- departments with fewer than 5 employees (class script)
SELECT DepartmentID, DepartmentName
FROM Department d
WHERE EXISTS (
    SELECT 1 FROM Employees e
    WHERE e.DepartmentID = d.DepartmentID
    GROUP BY e.DepartmentID
    HAVING COUNT(*) < 5);

SELECT * FROM Employees WHERE DepartmentID IN (1, 2, 4);

-- NULL trap: returns NO rows, because EmployeeID 19 has DepartmentID NULL -> use NOT EXISTS
SELECT * FROM Department
WHERE DepartmentID NOT IN (SELECT DepartmentID FROM Employees);

-- ANY and ALL (slide 43)
-- more than at least one dept-20 salary  (= Salary > MIN(...) -> above 45560)
SELECT FirstName, Salary FROM Employees
WHERE Salary > ANY (SELECT Salary FROM Employees WHERE DepartmentID = 20);

-- more than every dept-20 salary  (= Salary > MAX(...) -> only Liam, 75000)
SELECT FirstName, Salary FROM Employees
WHERE Salary > ALL (SELECT Salary FROM Employees WHERE DepartmentID = 20);

-- class script uses dept 10, which is empty: > ANY returns nothing, > ALL returns every row
SELECT EmployeeID, FirstName, Salary FROM Employees
WHERE Salary > ANY (SELECT Salary FROM Employees WHERE DepartmentID = 10);
SELECT EmployeeID, FirstName, Salary FROM Employees
WHERE Salary > ALL (SELECT Salary FROM Employees WHERE DepartmentID = 10);

-- Common Table Expressions (slide 44)
WITH DeptAvg AS (
    SELECT DepartmentID, AVG(Salary) AS AvgSal
    FROM Employees
    GROUP BY DepartmentID
)
SELECT e.FirstName, e.Salary, d.AvgSal
FROM Employees e
JOIN DeptAvg d ON e.DepartmentID = d.DepartmentID
WHERE e.Salary > d.AvgSal;

-- recursive CTE: reporting chain from Liam down
WITH RECURSIVE Chain AS (
  SELECT EmployeeID, FirstName, 1 AS Lvl
  FROM Employees WHERE EmployeeID = 16
  UNION ALL
  SELECT e.EmployeeID, e.FirstName, c.Lvl + 1
  FROM Employees e
  JOIN Chain c ON e.ManagerID = c.EmployeeID
)
SELECT * FROM Chain;

-- Window functions: ROW_NUMBER, RANK, DENSE_RANK (slide 45)
SELECT FirstName, Salary,
  ROW_NUMBER() OVER (ORDER BY Salary DESC) AS RowNum,
  RANK()       OVER (ORDER BY Salary DESC) AS Rnk,
  DENSE_RANK() OVER (ORDER BY Salary DESC) AS DenseRnk
FROM Employees;

-- RANK is reserved in MySQL 8, hence the backticks
SELECT EmployeeID, FirstName, LastName, DepartmentID, Salary,
       ROW_NUMBER() OVER (PARTITION BY DepartmentID ORDER BY Salary DESC) AS `Rank`
FROM Employees;

-- PARTITION BY, running total (slide 46)
SELECT FirstName, DepartmentID, Salary,
  ROW_NUMBER() OVER (PARTITION BY DepartmentID ORDER BY Salary DESC) AS RankInDept,
  SUM(Salary)  OVER (PARTITION BY DepartmentID ORDER BY Salary)      AS RunningTotal
FROM Employees
ORDER BY DepartmentID, Salary;

-- LAG / LEAD
SELECT EmployeeID, FirstName, DepartmentID, Salary,
       LAG(Salary, 1)  OVER (PARTITION BY DepartmentID ORDER BY Salary) AS PreviousSalary,
       LEAD(Salary, 1) OVER (PARTITION BY DepartmentID ORDER BY Salary) AS NextSalary
FROM Employees;

-- NTILE: quartiles
SELECT EmployeeID, FirstName, Salary,
       NTILE(4) OVER (ORDER BY Salary DESC) AS SalaryQuartile
FROM Employees;

-- FIRST_VALUE: highest salary in each department
SELECT EmployeeID, FirstName, DepartmentID, Salary,
       FIRST_VALUE(Salary) OVER (PARTITION BY DepartmentID ORDER BY Salary DESC) AS HighestSalary
FROM Employees;

-- LAST_VALUE: lowest salary in each department (ORDER BY ... DESC, full frame)
SELECT EmployeeID, FirstName, DepartmentID, Salary,
       LAST_VALUE(Salary) OVER (PARTITION BY DepartmentID ORDER BY Salary DESC
           ROWS BETWEEN UNBOUNDED PRECEDING AND UNBOUNDED FOLLOWING) AS LowestSalary
FROM Employees;

-- cumulative salary, 3-row moving average and moving sum
SELECT EmployeeID, FirstName, Salary,
       SUM(Salary) OVER (ORDER BY Salary DESC) AS CumulativeSalary,
       AVG(Salary) OVER (ORDER BY Salary ROWS BETWEEN 2 PRECEDING AND CURRENT ROW) AS MovingAvgSalary,
       SUM(Salary) OVER (ORDER BY Salary ROWS BETWEEN 2 PRECEDING AND CURRENT ROW) AS MovingTotalSalary
FROM Employees;


-- =====================================================================
-- MODULE 09 · SQL FUNCTIONS
-- =====================================================================

-- String functions (slide 48)
SELECT CONCAT(FirstName, ' ', LastName)        AS FullName,
       CONCAT_WS(', ', LastName, FirstName)    AS Sortable,
       UPPER(LastName)                         AS Upper_,
       LENGTH(LastName)                        AS Len,
       SUBSTRING(FirstName, 1, 3)              AS First3,
       LPAD(EmployeeID, 5, '0')                AS PaddedID
FROM Employees;
SELECT REPLACE('Hydrabad', 'dra', 'dera');     -- Hyderabad

-- Numeric functions
SELECT ROUND(55196.923, 2), TRUNCATE(53000.987, 1), CEIL(45560.2),
       FLOOR(45560.8), MOD(17, 5), ABS(-500), POWER(2, 10);

-- CONCAT returns NULL if any argument is NULL, so wrap Mike's LastName
SELECT CONCAT(FirstName, ' ', IFNULL(LastName, '')) AS FullName,
       ROUND(Salary / 12, 2) AS Monthly
FROM Employees;

-- Date and time functions (slide 49)
SELECT NOW(), CURDATE();
SELECT FirstName, HireDate,
       YEAR(HireDate)                               AS Yr,
       MONTHNAME(HireDate)                          AS Mon,
       DATEDIFF(CURDATE(), HireDate)                AS DaysEmployed,
       TIMESTAMPDIFF(MONTH, HireDate, CURDATE())    AS MonthsEmployed,
       DATE_ADD(HireDate, INTERVAL 6 MONTH)         AS ProbationEnd,
       DATE_FORMAT(HireDate, '%d-%b-%Y')            AS Pretty
FROM Employees;

-- Conversion functions
SELECT CAST(Salary AS UNSIGNED), CAST(EmployeeID AS CHAR) FROM Employees;
SELECT CAST('2024-01-30' AS DATE),
       CONVERT('123', SIGNED),
       STR_TO_DATE('30/01/2024', '%d/%m/%Y'),
       FORMAT(75000, 2);

-- NULL handling, IF() and CASE (slide 50)
SELECT FirstName,
  IFNULL(LastName, '(none)')              AS LastName,
  COALESCE(DepartmentID, 0)               AS DeptID,
  NULLIF(Salary, 0)                       AS SafeSalary,
  IF(Salary >= 60000, 'Senior', 'Junior') AS Level,
  CASE
    WHEN HireDate >= CURDATE() - INTERVAL 1 YEAR THEN 'New'
    WHEN HireDate >= CURDATE() - INTERVAL 5 YEAR THEN 'Experienced'
    ELSE 'Veteran'
  END AS TenureStatus
FROM Employees;

-- User-defined function (slide 51)
-- If binary logging is on you may need (admin):
-- SET GLOBAL log_bin_trust_function_creators = 1;
DELIMITER //
CREATE FUNCTION fn_SalaryBand(p_salary DECIMAL(10,2))
RETURNS VARCHAR(10)
DETERMINISTIC
BEGIN
    RETURN CASE
        WHEN p_salary < 50000 THEN 'Low'
        WHEN p_salary < 70000 THEN 'Medium'
        ELSE 'High'
    END;
END //
DELIMITER ;

SELECT FirstName, Salary, fn_SalaryBand(Salary) AS Band
FROM Employees WHERE fn_SalaryBand(Salary) = 'High';


-- =====================================================================
-- MODULE 10 · ADVANCED DATABASE OBJECTS
-- =====================================================================

-- Indexes (slide 53)
CREATE INDEX idx_firstname ON Employee (FirstName);
CREATE INDEX idx_multicol  ON Employee (FirstName, LastName);

-- EXPECTED ERROR 1062: both Ethan Adams rows were hired on 2024-06-30
-- CREATE UNIQUE INDEX idx_hire ON Employee (HireDate);

SHOW INDEXES FROM Employee;
DROP INDEX idx_multicol ON Employee;
EXPLAIN SELECT * FROM Employee WHERE FirstName = 'Nina';   -- key: idx_firstname

-- Views (slide 54)
CREATE OR REPLACE VIEW vw_EmployeeDept AS
SELECT e.EmployeeID, e.FirstName, e.Salary, d.DepartmentName
FROM Employee e
LEFT JOIN Department d ON e.DepartmentID = d.DepartmentID;

SELECT * FROM vw_EmployeeDept WHERE Salary > 50000;

-- Updatable view with CHECK OPTION
CREATE VIEW vw_HighEarners AS
SELECT EmployeeID, FirstName, Salary
FROM Employees
WHERE Salary > 60000
WITH CHECK OPTION;

START TRANSACTION;
UPDATE vw_HighEarners SET Salary = 80000 WHERE EmployeeID = 16;
-- EXPECTED ERROR 1369 (CHECK OPTION failed):
-- UPDATE vw_HighEarners SET Salary = 40000 WHERE EmployeeID = 16;
ROLLBACK;

-- Stored procedure with IN, OUT, INOUT (slide 55)
DELIMITER //
CREATE PROCEDURE sp_DeptRaise(
    IN    p_dept  INT,
    OUT   p_count INT,
    INOUT p_pct   DECIMAL(5,2))
BEGIN
  SELECT COUNT(*) INTO p_count
  FROM Employees WHERE DepartmentID = p_dept;
  IF p_count < 3 THEN SET p_pct = p_pct + 2; END IF;
  UPDATE Employees
  SET Salary = Salary * (1 + p_pct / 100)
  WHERE DepartmentID = p_dept;
END //
DELIMITER ;

START TRANSACTION;
SET @pct = 5;
CALL sp_DeptRaise(5, @cnt, @pct);
SELECT @cnt AS Employees, @pct AS AppliedPct;   -- dept 5 has 2 people -> 2, 7.00
ROLLBACK;

-- Triggers (slide 56)
DELIMITER //
CREATE TRIGGER trg_emp_before_ins
BEFORE INSERT ON Employees
FOR EACH ROW
BEGIN
  IF NEW.Salary < 0 THEN
    SIGNAL SQLSTATE '45000'
    SET MESSAGE_TEXT = 'Salary cannot be negative';
  END IF;
  SET NEW.FirstName = TRIM(NEW.FirstName);
END //
DELIMITER ;

-- EXPECTED ERROR 1644: 'Salary cannot be negative'
-- INSERT INTO Employees (EmployeeID, FirstName, Salary) VALUES (99, 'Test', -1);

CREATE TABLE SalaryAudit (
  AuditID    INT AUTO_INCREMENT PRIMARY KEY,
  EmployeeID INT,
  OldSalary  DECIMAL(10,2),
  NewSalary  DECIMAL(10,2),
  ChangedBy  VARCHAR(100),
  ChangedAt  DATETIME
);

CREATE TRIGGER trg_salary_audit
AFTER UPDATE ON Employees
FOR EACH ROW
  INSERT INTO SalaryAudit (EmployeeID, OldSalary, NewSalary, ChangedBy, ChangedAt)
  SELECT OLD.EmployeeID, OLD.Salary, NEW.Salary, CURRENT_USER(), NOW()
  FROM DUAL WHERE OLD.Salary <> NEW.Salary;

-- Sequences and AUTO_INCREMENT (slide 57)
-- (Oracle / PostgreSQL / SQL Server only — MySQL has no SEQUENCE object)
-- CREATE SEQUENCE emp_seq START WITH 100 INCREMENT BY 1;

CREATE TABLE Ticket (
    TicketID INT AUTO_INCREMENT PRIMARY KEY,
    Title    VARCHAR(100)
) AUTO_INCREMENT = 1000;                          -- start value

INSERT INTO Ticket (Title) VALUES ('Laptop');     -- 1000
INSERT INTO Ticket (Title) VALUES ('Access');     -- 1001
SELECT LAST_INSERT_ID();                          -- 1001

ALTER TABLE Ticket AUTO_INCREMENT = 5000;         -- jump ahead
SHOW TABLE STATUS LIKE 'Ticket';                  -- Auto_increment = next value
SET @@auto_increment_increment = 2;               -- step (this session)
SET @@auto_increment_increment = 1;               -- back to normal


-- =====================================================================
-- MODULE 11 · DATABASE TRANSACTIONS
-- =====================================================================

-- START, COMMIT, ROLLBACK, SAVEPOINT — the class-script version (slide 60)
-- Saves NOTHING: BeforeOrderDetailInsert was set before the Orders insert.
START TRANSACTION;
SAVEPOINT BeforeOrderDetailInsert;

INSERT INTO Orders (OrderDate) VALUES ('2024-08-06');
SET @LastOrderID = LAST_INSERT_ID();
INSERT INTO OrderDetails (OrderID, ProductName, Quantity, Price)
VALUES (@LastOrderID, 'Product A', 10, 100.00);
SAVEPOINT AfterOrderDetailInsert;

INSERT INTO OrderDetails (OrderID, ProductName, Quantity, Price)
VALUES (@LastOrderID, 'Product B', 5, 50.00);

ROLLBACK TO SAVEPOINT BeforeOrderDetailInsert;
RELEASE SAVEPOINT BeforeOrderDetailInsert;
COMMIT;

SELECT * FROM Orders;          -- empty
SELECT * FROM OrderDetails;    -- empty

-- Isolation levels (slide 61)
SELECT @@transaction_isolation;                          -- REPEATABLE-READ
SET SESSION TRANSACTION ISOLATION LEVEL READ COMMITTED;  -- this session
SET SESSION TRANSACTION ISOLATION LEVEL REPEATABLE READ; -- back to the default
-- SET TRANSACTION ISOLATION LEVEL SERIALIZABLE;         -- next transaction only

-- Dirty / non-repeatable / phantom reads (slide 62)
-- Run in TWO sessions (two Workbench tabs), one line at a time:
--
-- Dirty read (A at READ UNCOMMITTED):
--   A: SET SESSION TRANSACTION ISOLATION LEVEL READ UNCOMMITTED; START TRANSACTION;
--   B: START TRANSACTION; UPDATE Employees SET Salary = 90000 WHERE EmployeeID = 16;
--   A: SELECT Salary FROM Employees WHERE EmployeeID = 16;   -- 90000
--   B: ROLLBACK;
--
-- Non-repeatable read (A at READ COMMITTED):
--   A: SET SESSION TRANSACTION ISOLATION LEVEL READ COMMITTED; START TRANSACTION;
--   A: SELECT Salary FROM Employees WHERE EmployeeID = 16;   -- 75000
--   B: UPDATE Employees SET Salary = 80000 WHERE EmployeeID = 16; COMMIT;
--   A: SELECT Salary FROM Employees WHERE EmployeeID = 16;   -- 80000
--
-- Phantom read (A at READ COMMITTED):
--   A: START TRANSACTION; SELECT COUNT(*) FROM Employees WHERE DepartmentID = 3;  -- 3
--   B: INSERT INTO Employees VALUES (21, 'New', 'Hire', 50000, CURDATE(), 3, NULL); COMMIT;
--   A: SELECT COUNT(*) FROM Employees WHERE DepartmentID = 3;  -- 4

-- Deadlock (slide 63) — two sessions:
--   A: START TRANSACTION; UPDATE Employees SET Salary = Salary + 1 WHERE EmployeeID = 3;
--   B: START TRANSACTION; UPDATE Employees SET Salary = Salary + 1 WHERE EmployeeID = 4;
--   A: UPDATE Employees SET Salary = Salary + 1 WHERE EmployeeID = 4;   -- waits for B
--   B: UPDATE Employees SET Salary = Salary + 1 WHERE EmployeeID = 3;   -- ERROR 1213: deadlock
--   SHOW ENGINE INNODB STATUS;   -- LATEST DETECTED DEADLOCK

-- Locking reads
START TRANSACTION;
SELECT Salary FROM Employees WHERE EmployeeID = 16 FOR UPDATE;   -- exclusive row lock
SELECT Salary FROM Employees WHERE EmployeeID = 4  FOR SHARE;    -- shared row lock
ROLLBACK;


-- =====================================================================
-- MODULE 12 · DCL – DATA CONTROL LANGUAGE   (needs an admin account)
-- =====================================================================

-- Users, GRANT, REVOKE (slide 65)
CREATE USER IF NOT EXISTS 'wiprouser1'@'localhost' IDENTIFIED BY 'wipro';
SELECT User, Host FROM mysql.user;

GRANT SELECT, INSERT ON wipro.Employees TO 'wiprouser1'@'localhost';   -- table level
GRANT SELECT (FirstName, Salary) ON wipro.Employees TO 'wiprouser1'@'localhost';  -- column level
GRANT ALL PRIVILEGES ON wipro.* TO 'wiprouser1'@'localhost';           -- database level

REVOKE INSERT ON wipro.Employees FROM 'wiprouser1'@'localhost';
REVOKE ALL PRIVILEGES, GRANT OPTION FROM 'wiprouser1'@'localhost';
SHOW GRANTS FOR 'wiprouser1'@'localhost';

-- Role-based access control (slide 66)
CREATE ROLE IF NOT EXISTS 'manager_role', 'analyst_role';

-- give the role its privileges first
GRANT SELECT, INSERT, UPDATE ON wipro.* TO 'manager_role';
GRANT SELECT ON wipro.vw_EmployeeDept TO 'analyst_role';

GRANT 'manager_role' TO 'wiprouser1'@'localhost';
SET DEFAULT ROLE 'manager_role' TO 'wiprouser1'@'localhost';
SHOW GRANTS FOR 'wiprouser1'@'localhost' USING 'manager_role';

REVOKE 'manager_role' FROM 'wiprouser1'@'localhost';
DROP ROLE 'manager_role', 'analyst_role';
DROP USER 'wiprouser1'@'localhost';


-- =====================================================================
-- MODULE 13 · TCL – TRANSACTION CONTROL LANGUAGE
-- =====================================================================

-- Corrected savepoint example (slide 68): keeps the order and Product A
START TRANSACTION;
INSERT INTO Orders (OrderDate) VALUES ('2024-08-06');
SET @LastOrderID = LAST_INSERT_ID();
SAVEPOINT s1;
INSERT INTO OrderDetails (OrderID, ProductName, Quantity, Price)
VALUES (@LastOrderID, 'Product A', 10, 100.00);
SAVEPOINT s2;
INSERT INTO OrderDetails (OrderID, ProductName, Quantity, Price)
VALUES (@LastOrderID, 'Product B', 5, 50.00);
ROLLBACK TO SAVEPOINT s2;      -- undoes Product B only
RELEASE SAVEPOINT s1;
COMMIT;

SELECT o.OrderID, o.OrderDate, d.ProductName, d.Quantity, d.Price
FROM Orders o JOIN OrderDetails d ON d.OrderID = o.OrderID;   -- order + Product A


-- =====================================================================
-- MODULE 14 · PRACTICAL SQL CASE STUDIES
-- =====================================================================

-- Case 1 · Employee and department management (slide 70)
INSERT INTO Department (DepartmentName, Location)
VALUES ('Engineering', 'Pune');

UPDATE Employee SET DepartmentID = 2
WHERE EmployeeID IN (3, 4);

SELECT e.EmployeeID, e.FirstName,
       IFNULL(d.DepartmentName, 'Unassigned') AS Dept
FROM Employee e
LEFT JOIN Department d ON e.DepartmentID = d.DepartmentID;

-- Case 2 · Department-wise salary analysis
SELECT d.DepartmentName,
       COUNT(e.EmployeeID)     AS Headcount,
       SUM(e.Salary)           AS TotalPayroll,
       ROUND(AVG(e.Salary), 2) AS AvgSalary,
       MAX(e.Salary)           AS TopSalary
FROM Department d
LEFT JOIN Employee e ON e.DepartmentID = d.DepartmentID
GROUP BY d.DepartmentID, d.DepartmentName
ORDER BY TotalPayroll DESC;

-- Case 3 · Highest and second-highest salary (slide 71)
SELECT MAX(Salary) AS Highest FROM Employees;

SELECT MAX(Salary) AS SecondHighest FROM Employees
WHERE Salary < (SELECT MAX(Salary) FROM Employees);

SELECT DISTINCT Salary FROM Employees
ORDER BY Salary DESC LIMIT 1 OFFSET 1;

SELECT DISTINCT Salary FROM (
  SELECT Salary, DENSE_RANK() OVER (ORDER BY Salary DESC) AS r
  FROM Employees) t
WHERE r = 2;

-- Case 4 · Employees above their department's average -> Nina, Liam, Sophia, Mike
SELECT FirstName, DepartmentID, Salary, DeptAvg
FROM (
  SELECT e.*, AVG(Salary) OVER (PARTITION BY DepartmentID) AS DeptAvg
  FROM Employees e) t
WHERE Salary > DeptAvg;

-- Case 5 · Employee joining date analysis (slide 72)
SELECT YEAR(HireDate) AS Yr,
       MONTHNAME(HireDate) AS Mon,
       COUNT(*) AS Hires
FROM Employees
GROUP BY Yr, MONTH(HireDate), Mon
ORDER BY Yr, MONTH(HireDate);

SELECT FirstName, HireDate,
       TIMESTAMPDIFF(MONTH, HireDate, CURDATE()) AS MonthsServed
FROM Employees
WHERE HireDate >= CURDATE() - INTERVAL 3 YEAR;

SELECT employeeid, firstname, lastname, hiredate,
       CASE
           WHEN hiredate >= DATE_SUB(CURDATE(), INTERVAL 1 YEAR) THEN 'New'
           WHEN hiredate >= DATE_SUB(CURDATE(), INTERVAL 5 YEAR) THEN 'Experienced'
           ELSE 'Veteran'
       END AS tenure_status
FROM Employees;

-- Case 6 · Department-wise employee count
-- COUNT(e.EmployeeID), not COUNT(*): empty departments show 0, not 1
SELECT d.DepartmentName,
       COUNT(e.EmployeeID) AS Employees
FROM Department d
LEFT JOIN Employees e ON e.DepartmentID = d.DepartmentID
GROUP BY d.DepartmentID, d.DepartmentName
ORDER BY Employees DESC;

-- Case 7 · Employees without departments (slide 73)
SELECT * FROM Employees
WHERE DepartmentID IS NULL;                -- ID 19

SELECT e.EmployeeID, e.FirstName, e.DepartmentID
FROM Employees e
LEFT JOIN Department d ON e.DepartmentID = d.DepartmentID
WHERE d.DepartmentID IS NULL
  AND e.DepartmentID IS NOT NULL;          -- department ID that doesn't exist

-- Case 8 · Departments without employees
SELECT d.DepartmentID, d.DepartmentName
FROM Department d
WHERE NOT EXISTS (
  SELECT 1 FROM Employees e
  WHERE e.DepartmentID = d.DepartmentID);

SELECT d.*                                 -- the same as an anti-join
FROM Department d
LEFT JOIN Employees e ON e.DepartmentID = d.DepartmentID
WHERE e.EmployeeID IS NULL;

-- Case 9 · Salary ranking with window functions (slide 74)
SELECT FirstName, DepartmentID, Salary,
  DENSE_RANK() OVER (ORDER BY Salary DESC) AS CompanyRank,
  RANK() OVER (PARTITION BY DepartmentID ORDER BY Salary DESC) AS DeptRank
FROM Employees
ORDER BY CompanyRank;

-- top earner in each department
SELECT * FROM (
  SELECT e.*, ROW_NUMBER() OVER (PARTITION BY DepartmentID ORDER BY Salary DESC) AS rn
  FROM Employees e) t
WHERE rn = 1;

-- Case 10 · Payroll management (PF at 12% is illustrative)
SELECT EmployeeID,
  CONCAT_WS(' ', FirstName, LastName) AS Name,
  Salary                        AS Annual,
  ROUND(Salary / 12, 2)         AS Monthly,
  ROUND(Salary / 12 * 0.12, 2)  AS PF_12pct,
  ROUND(Salary / 12 * 0.88, 2)  AS NetMonthly
FROM Employees
ORDER BY Annual DESC;

-- payroll per department + grand total
SELECT IF(GROUPING(DepartmentID), 'All', DepartmentID) AS Dept,
       SUM(Salary) AS Payroll
FROM Employees
GROUP BY DepartmentID WITH ROLLUP;

-- Case 11 · Salary audit using a trigger (slide 75) — uses trg_salary_audit
-- This one COMMITS: department 3 really gets a 10% raise.
START TRANSACTION;
UPDATE Employees SET Salary = Salary * 1.10
WHERE DepartmentID = 3;
COMMIT;

SELECT a.EmployeeID, e.FirstName,
       a.OldSalary, a.NewSalary,
       ROUND((a.NewSalary - a.OldSalary) / a.OldSalary * 100, 1) AS PctChange,
       a.ChangedBy, a.ChangedAt
FROM SalaryAudit a
JOIN Employees e USING (EmployeeID)
ORDER BY a.ChangedAt DESC;                 -- Laura, Nina, John: +10.0%

-- Case 12 · Employee–project many-to-many
INSERT INTO Project (ProjectName, StartDate)
VALUES ('HR Portal', '2024-09-01'),
       ('Mobile App', '2024-10-15');
INSERT INTO EmployeeProject VALUES
  (1, 1, 'Lead'), (1, 2, 'Reviewer'),
  (2, 2, 'Developer');

SELECT p.ProjectName,
       COUNT(ep.EmployeeID) AS TeamSize,
       GROUP_CONCAT(e.FirstName) AS Team
FROM Project p
LEFT JOIN EmployeeProject ep USING (ProjectID)
LEFT JOIN Employee e USING (EmployeeID)
GROUP BY p.ProjectID, p.ProjectName;

-- the Module 7 multi-table join now returns rows
SELECT e.FirstName, e.LastName, d.DepartmentName, p.ProjectName, ep.Role
FROM Employee e
JOIN Department d       ON e.DepartmentID = d.DepartmentID
JOIN EmployeeProject ep ON ep.EmployeeID  = e.EmployeeID
JOIN Project p          ON p.ProjectID    = ep.ProjectID
ORDER BY d.DepartmentName, e.LastName;


-- =====================================================================
-- MODULE 15 · PROMPTING AI TO GENERATE SQL
-- =====================================================================

-- Prompt (slide 77):
--   You are a MySQL 8 expert.
--   Schema:
--     Employees(EmployeeID PK, FirstName, LastName, Salary DECIMAL(10,2),
--               HireDate DATE, DepartmentID INT NULL)
--     Department(DepartmentID PK, DepartmentName, Location)
--   Task: For each department, list the employee(s) with the highest salary.
--   Rules: include ties; show 'Unassigned' when DepartmentID is NULL;
--          sort by department name.
--   Output: one SELECT statement, then a 2-line explanation. Do not modify any data.

-- Generated SQL (slide 78)
WITH ranked AS (
  SELECT e.*,
    DENSE_RANK() OVER (PARTITION BY e.DepartmentID
      ORDER BY e.Salary DESC) AS rnk
  FROM Employees e
)
SELECT COALESCE(d.DepartmentName, 'Unassigned') AS Department,
       r.FirstName, r.LastName, r.Salary
FROM ranked r
LEFT JOIN Department d ON d.DepartmentID = r.DepartmentID
WHERE r.rnk = 1
ORDER BY Department;

-- Review fix: show the DepartmentID when the name is missing
WITH ranked AS (
  SELECT e.*,
    DENSE_RANK() OVER (PARTITION BY e.DepartmentID ORDER BY e.Salary DESC) AS rnk
  FROM Employees e
)
SELECT CASE
         WHEN r.DepartmentID IS NULL THEN 'Unassigned'
         ELSE COALESCE(d.DepartmentName, CONCAT('Dept ', r.DepartmentID))
       END AS Department,
       r.FirstName, r.LastName, r.Salary
FROM ranked r
LEFT JOIN Department d ON d.DepartmentID = r.DepartmentID
WHERE r.rnk = 1
ORDER BY Department;

-- Prompt (slide 79):
--   Write a MySQL transaction that gives department 3 a 10% raise. Preview the new
--   salaries first, report the rows changed, and leave COMMIT/ROLLBACK to me.
START TRANSACTION;
SELECT EmployeeID, FirstName, Salary,
  ROUND(Salary * 1.10, 2) AS NewSalary
FROM Employees WHERE DepartmentID = 3;     -- preview
UPDATE Employees
SET Salary = ROUND(Salary * 1.10, 2)
WHERE DepartmentID = 3;
SELECT ROW_COUNT() AS RowsChanged;         -- expect 3
ROLLBACK;                                  -- or COMMIT;


-- ---------------------------------------------------------------------
-- Optional: data import / export (paths must be allowed by secure_file_priv)
-- ---------------------------------------------------------------------
SHOW VARIABLES LIKE 'secure_file_priv';

-- CREATE TABLE Customers (
--     CustomerId       INT AUTO_INCREMENT PRIMARY KEY,
--     FirstName        VARCHAR(50) NOT NULL,
--     LastName         VARCHAR(50) NOT NULL,
--     Company          VARCHAR(100),
--     City             VARCHAR(50),
--     Country          VARCHAR(50),
--     Phone1           VARCHAR(20),
--     Phone2           VARCHAR(20),
--     Email            VARCHAR(100),
--     SubscriptionDate DATE,
--     Website          VARCHAR(100)
-- );
-- LOAD DATA INFILE '/path/allowed/by/secure_file_priv/customers-100.csv'
-- INTO TABLE Customers
-- FIELDS TERMINATED BY ',' ENCLOSED BY '"'
-- LINES TERMINATED BY '\n'
-- IGNORE 1 ROWS;

-- SELECT * FROM Employees
-- INTO OUTFILE '/path/allowed/by/secure_file_priv/employees.csv'
-- FIELDS TERMINATED BY ',' ENCLOSED BY '"'
-- LINES TERMINATED BY '\n';

SET SQL_SAFE_UPDATES = 1;   -- safe-update mode back on
-- ============================ END OF FILE ============================
