# JDBC, SQL Injection & MapStruct Interview Questions

## 1. JDBC Fundamentals

### 1. What is JDBC in Java?

- JDBC stands for **Java Database Connectivity**.
- It is a Java API used to connect Java applications with databases such as MySQL, Oracle, and PostgreSQL.
- It allows developers to execute SQL queries, retrieve records, and perform database operations.

### 2. What are the main steps to connect a Java application to MySQL using JDBC?

1. Import JDBC packages.
2. Load or register the MySQL JDBC driver.
3. Establish a database connection.
4. Create a `Statement` or `PreparedStatement`.
5. Execute SQL queries.
6. Process the `ResultSet`.
7. Close database resources.

### 3. What is a JDBC Driver?

- A JDBC Driver is a software component that enables Java applications to communicate with a database.
- For MySQL, we use the **MySQL Connector/J** driver.

### 4. What is MySQL Connector/J?

- MySQL Connector/J is the official JDBC driver for MySQL.
- It allows Java applications to communicate with MySQL databases.
- Maven dependency:

```xml
<dependency>
    <groupId>com.mysql</groupId>
    <artifactId>mysql-connector-j</artifactId>
    <version>9.5.0</version>
</dependency>
```

### 5. What is the DriverManager class in JDBC?

- `DriverManager` is a class that manages JDBC drivers.
- It provides the `getConnection()` method to establish a database connection.

```java
Connection con = DriverManager.getConnection(
    "jdbc:mysql://localhost:3306/testdb",
    "root",
    "password"
);
```

### 6. What is the Connection interface in JDBC?

- The `Connection` interface represents an active connection between a Java application and a database.
- It is used to create statements, manage transactions, and close connections.

```java
Connection con = DriverManager.getConnection(url, user, password);
```

### 7. What is the JDBC URL for MySQL?

- The JDBC URL specifies the database location and connection details.

```java
String url = "jdbc:mysql://localhost:3306/testdb";
```

- `jdbc` – JDBC protocol.
- `mysql` – Database type.
- `localhost` – Database server.
- `3306` – Default MySQL port.
- `testdb` – Database name.

---

## 2. JDBC Statements and Query Execution

### 8. What are the different types of statements in JDBC?

There are three main types:

1. **Statement** – Executes simple SQL queries.
2. **PreparedStatement** – Executes parameterized SQL queries.
3. **CallableStatement** – Executes stored procedures.

### 9. What is the difference between Statement and PreparedStatement?

| Statement | PreparedStatement |
|---|---|
| Executes static SQL queries | Executes parameterized SQL queries |
| Parameters are concatenated into SQL | Uses `?` placeholders |
| More vulnerable to SQL injection | Helps prevent SQL injection |
| Suitable for simple queries | Suitable for repeated parameterized queries |

Example:

```java
// Statement
Statement st = con.createStatement();

ResultSet rs = st.executeQuery(
    "SELECT * FROM users"
);

// PreparedStatement
PreparedStatement ps = con.prepareStatement(
    "SELECT * FROM users WHERE id = ?"
);

ps.setInt(1, 101);

ResultSet rs2 = ps.executeQuery();
```

### 10. What is PreparedStatement in JDBC?

- `PreparedStatement` is an interface used to execute parameterized SQL queries.
- It uses `?` placeholders for dynamic values.
- It improves security by preventing SQL injection when values are bound using its setter methods.

```java
String sql = "INSERT INTO users VALUES (?, ?, ?)";

PreparedStatement ps = con.prepareStatement(sql);

ps.setInt(1, 101);
ps.setString(2, "Ashu");
ps.setString(3, "ashu@gmail.com");

ps.executeUpdate();
```

### 11. What is the difference between execute(), executeQuery(), and executeUpdate()?

| Method | Purpose | Return type |
|---|---|---|
| `execute()` | Executes any SQL statement | `boolean` |
| `executeQuery()` | Executes SELECT queries | `ResultSet` |
| `executeUpdate()` | Executes INSERT, UPDATE, DELETE | `int` |

### 12. What is ResultSet in JDBC?

- `ResultSet` is an interface that stores the data returned by a SELECT query.
- It provides methods to retrieve column values.

```java
ResultSet rs = st.executeQuery("SELECT * FROM users");

while (rs.next()) {
    System.out.println(rs.getInt("id"));
    System.out.println(rs.getString("firstname"));
    System.out.println(rs.getString("email"));
}
```

### 13. What is the purpose of the next() method in ResultSet?

- The `next()` method moves the cursor to the next row.
- It returns `true` if a row exists.
- It returns `false` when there are no more rows.

### 14. How do you retrieve a particular column value from ResultSet?

Using getter methods:

```java
rs.getInt("id");
rs.getString("firstname");
rs.getString("email");
rs.getDouble("salary");
```

You can also use column indexes:

```java
rs.getInt(1);
rs.getString(2);
```

---

## 3. CRUD Operations Using JDBC

### 15. How do you insert a record into MySQL using JDBC?

```java
String sql = "INSERT INTO users (id, firstname, email) VALUES (?, ?, ?)";

PreparedStatement ps = con.prepareStatement(sql);

ps.setInt(1, 101);
ps.setString(2, "John");
ps.setString(3, "john@gmail.com");

int rows = ps.executeUpdate();

System.out.println(rows + " record inserted");
```

### 16. How do you retrieve records from MySQL using JDBC?

```java
String sql = "SELECT * FROM users";

PreparedStatement ps = con.prepareStatement(sql);

ResultSet rs = ps.executeQuery();

while (rs.next()) {
    System.out.println(rs.getInt("id"));
    System.out.println(rs.getString("firstname"));
}
```

### 17. How do you update a record using JDBC?

```java
String sql = "UPDATE users SET firstname = ? WHERE id = ?";

PreparedStatement ps = con.prepareStatement(sql);

ps.setString(1, "David");
ps.setInt(2, 101);

int rows = ps.executeUpdate();

System.out.println(rows + " record updated");
```

### 18. How do you delete a record using JDBC?

```java
String sql = "DELETE FROM users WHERE id = ?";

PreparedStatement ps = con.prepareStatement(sql);

ps.setInt(1, 101);

int rows = ps.executeUpdate();

System.out.println(rows + " record deleted");
```

---

## 4. JDBC Transactions and Exception Handling

### 19. What is a transaction in JDBC?

- A transaction is a group of SQL operations treated as a single unit.
- Either all operations succeed or all operations are rolled back.
- It helps maintain data consistency.

### 20. What is auto-commit in JDBC?

- By default, JDBC connections use auto-commit mode.
- Every SQL statement is committed automatically after execution.
- We can disable it using:

```java
con.setAutoCommit(false);
```

### 21. What are commit() and rollback() methods in JDBC?

- `commit()` permanently saves the changes made during a transaction.
- `rollback()` cancels the changes made during the current transaction.

Example:

```java
try {
    con.setAutoCommit(false);

    Statement st = con.createStatement();

    st.executeUpdate(
        "UPDATE accounts SET balance = balance - 1000 WHERE id = 1"
    );

    st.executeUpdate(
        "UPDATE accounts SET balance = balance + 1000 WHERE id = 2"
    );

    con.commit();

} catch (SQLException e) {
    con.rollback();
}
```

### 22. What is SQLException in JDBC?

- `SQLException` is an exception thrown when database-related errors occur.
- Examples include invalid SQL queries, connection failures, and constraint violations.

```java
try {
    Connection con = DriverManager.getConnection(url, user, password);
} catch (SQLException e) {
    System.out.println(e.getMessage());
}
```

---

## 5. JDBC Advanced and Practical Questions

### 23. What is the difference between ResultSet and RowSet?

| ResultSet | RowSet |
|---|---|
| Represents query results | Enhanced version of ResultSet |
| Usually connected to database | Can be connected or disconnected |
| Generally not serializable | Supports serialization |
| Limited JavaBean support | Supports JavaBean features |

### 24. What is Batch Processing in JDBC?

- Batch processing allows multiple SQL statements to be executed together.
- It reduces the number of database communication calls and can improve performance.

Example:

```java
String sql = "INSERT INTO users (id, firstname) VALUES (?, ?)";

PreparedStatement ps = con.prepareStatement(sql);

ps.setInt(1, 101);
ps.setString(2, "John");
ps.addBatch();

ps.setInt(1, 102);
ps.setString(2, "David");
ps.addBatch();

int[] results = ps.executeBatch();
```

---

## 5 Basic Interview Questions on SQL Injection

### 1. What is SQL Injection?

- SQL Injection is a security vulnerability in which an attacker inserts malicious SQL statements into application input fields to manipulate the database.
- It can be used to access unauthorized data, modify records, or delete database information.

### 2. How does SQL Injection happen?

- SQL Injection occurs when an application directly concatenates user input into an SQL query without proper validation or parameterization.
- Example:

```java
String query = "SELECT * FROM users WHERE email = '" + email + "'";
```

### 3. What is the role of PreparedStatement in preventing SQL Injection?

- `PreparedStatement` uses parameterized queries to separate SQL instructions from user-provided data.
- Example:

```java
String query = "SELECT * FROM users WHERE email = ?";
PreparedStatement ps = connection.prepareStatement(query);
ps.setString(1, email);
```

### 4. What is the difference between Statement and PreparedStatement?

| Statement | PreparedStatement |
|---|---|
| Executes regular SQL queries. | Executes parameterized SQL queries. |
| Often uses string concatenation for dynamic input. | Uses placeholders (`?`) for input values. |
| More vulnerable to SQL Injection when input is concatenated. | Helps prevent SQL Injection. |

### 5. How can developers prevent SQL Injection attacks?

- Use `PreparedStatement` instead of string concatenation.
- Validate user inputs.
- Apply proper database permissions.
- Avoid exposing database error details to users.
- Use parameterized queries in database operations.

---

## Most Common MapStruct Interview Questions (With Answers)

### 1. What is MapStruct in Java?

- MapStruct is a Java annotation-based code generation library used to map data between different Java objects.
- It is commonly used to convert Entity objects into DTOs and DTOs into Entity objects.
- It generates mapping implementation code at compile time.

### 2. Why do we use MapStruct?

- Reduces boilerplate code.
- Avoids writing repetitive getter and setter methods.
- Improves code readability and maintainability.
- Generates type-safe mapping code at compile time.
- Makes object conversion easier in layered applications.

### 3. What is the purpose of the @Mapper annotation in MapStruct?

- `@Mapper` is used to mark an interface as a MapStruct mapper.
- MapStruct generates an implementation class for that interface during compilation.
- The generated class contains the actual mapping logic.

Example:

```java
@Mapper
public interface UserMapper {

    UserDTO toDTO(User user);

    User toEntity(UserDTO dto);
}
```

### 4. What is the purpose of the @Mapping annotation in MapStruct?

- `@Mapping` is used to customize the mapping between source and target object properties.
- It is useful when source and target field names are different.

Example:

```java
@Mapper
public interface UserMapper {

    @Mapping(source = "firstName", target = "name")
    UserDTO toDTO(User user);
}
```

Here:

- `firstName` is the source property.
- `name` is the target property.

### 5. How do you use MapStruct in a Java application?

- First, add the MapStruct dependency and annotation processor.
- Create source and target classes.
- Create a mapper interface using `@Mapper`.
- MapStruct generates the implementation during compilation.
- Use the generated mapper in your application.

Example:

```java
@Mapper
public interface UserMapper {

    UserMapper INSTANCE =
        Mappers.getMapper(UserMapper.class);

    UserDTO toDTO(User user);
}
```

Usage:

```java
UserDTO dto = UserMapper.INSTANCE.toDTO(user);
```
