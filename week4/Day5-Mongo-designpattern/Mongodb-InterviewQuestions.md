# MongoDB Beginner Assessment

**Level:** Beginner

**Purpose:** To assess participants' fundamental knowledge of MongoDB, NoSQL concepts, database structure, CRUD operations, and basic querying.

---

## Section 1: MongoDB Fundamentals

### 1. What is MongoDB?

**Answer:** MongoDB is an open-source, NoSQL, document-oriented database. It stores data in flexible, JSON-like documents called BSON documents instead of rows and columns.

### 2. What is the difference between SQL and NoSQL databases?

**Answer:**

| SQL | NoSQL |
|---|---|
| Relational database | Non-relational database |
| Stores data in tables | Stores data in documents, key-value pairs, etc. |
| Fixed schema | Flexible schema |
| Uses SQL | Uses database-specific query methods |
| Example: MySQL | Example: MongoDB |

### 3. Is MongoDB a relational or non-relational database?

**Answer:** MongoDB is a non-relational (NoSQL) database. It stores data in collections containing documents rather than relational tables.

### 4. What is a database in MongoDB?

**Answer:** A database is a container that stores collections. Each MongoDB database can contain multiple collections.

### 5. What is a collection in MongoDB?

**Answer:** A collection is a group of related documents. It is similar to a table in a relational database.

### 6. What is a document in MongoDB?

**Answer:** A document is an individual record stored in a collection. It consists of field-value pairs.

**Example:**

```json
{
  "_id": 101,
  "name": "John",
  "age": 25,
  "city": "Pune"
}
```

### 7. What is the difference between a collection and a document?

**Answer:**

- **Collection:** A group of related documents.
- **Document:** An individual record inside a collection.

For example, an `employees` collection may contain multiple employee documents.

### 8. What is BSON in MongoDB?

**Answer:** BSON stands for Binary JSON. It is the binary-encoded format MongoDB uses to store documents. It supports additional data types such as `Date`, `ObjectId`, and binary data.

### 9. What is the default port number used by MongoDB?

**Answer:** The default MongoDB server port is **27017**.

### 10. What is the purpose of the `_id` field in MongoDB?

**Answer:** The `_id` field uniquely identifies each document within a collection. MongoDB automatically generates an `ObjectId` if we do not provide an `_id` value when inserting a document.

---

## Section 2: MongoDB CRUD Operations

### 11. What are CRUD operations in MongoDB?

**Answer:** CRUD represents the four basic database operations:

- **Create** – Insert new documents.
- **Read** – Retrieve documents.
- **Update** – Modify existing documents.
- **Delete** – Remove documents.

### 12. Which command is used to create or switch to a database?

**Answer:** We use the `use` command.

```javascript
use companyDB
```

It switches to the specified database. MongoDB creates the database physically when data is first stored in it.

### 13. Which command is used to create a collection?

**Answer:** We use `createCollection()`.

```javascript
db.createCollection("employees")
```

### 14. What is the difference between `insertOne()` and `insertMany()`?

**Answer:**

- `insertOne()` inserts a single document.
- `insertMany()` inserts multiple documents.

**Example:**

```javascript
db.employees.insertOne({
    name: "John",
    age: 25
})
```

```javascript
db.employees.insertMany([
    { name: "John", age: 25 },
    { name: "David", age: 30 }
])
```

### 15. What is the difference between `find()` and `findOne()`?

**Answer:**

- `find()` retrieves all documents matching the specified condition and returns a cursor.
- `findOne()` returns only the first matching document.

**Example:**

```javascript
db.employees.find()
```

```javascript
db.employees.findOne({ name: "John" })
```

### 16. How do you retrieve all documents from a collection?

**Answer:** Use the `find()` method without any filter.

```javascript
db.employees.find()
```

### 17. What is the difference between `updateOne()` and `updateMany()`?

**Answer:**

- `updateOne()` updates the first document matching the condition.
- `updateMany()` updates all documents matching the condition.

**Example:**

```javascript
db.employees.updateOne(
    { name: "John" },
    { $set: { age: 26 } }
)
```

### 18. Which operator is used to update a specific field in a document?

**Answer:** The `$set` operator is used to set or update a particular field without replacing the entire document.

**Example:**

```javascript
db.employees.updateOne(
    { name: "John" },
    { $set: { city: "Mumbai" } }
)
```

### 19. What is the difference between `deleteOne()` and `deleteMany()`?

**Answer:**

- `deleteOne()` deletes the first document matching the condition.
- `deleteMany()` deletes all documents matching the condition.

**Example:**

```javascript
db.employees.deleteOne({ name: "John" })
```

```javascript
db.employees.deleteMany({ city: "Pune" })
```

### 20. How do you count the number of documents in a collection?

**Answer:** Use the `countDocuments()` method.

```javascript
db.employees.countDocuments()
```

To count documents matching a condition:

```javascript
db.employees.countDocuments({ city: "Pune" })
```

---

## Section 3: Basic Concepts and Querying

### 21. What is the purpose of the filter condition in MongoDB queries?

**Answer:** A filter condition is used to retrieve documents that satisfy a particular condition.

**Example:**

```javascript
db.employees.find({ age: 25 })
```

This retrieves employees whose age is 25.

### 22. What is the difference between `$gt` and `$lt` operators?

**Answer:**

- `$gt` means greater than.
- `$lt` means less than.

**Example:**

```javascript
db.employees.find({ age: { $gt: 25 } })
```

Returns employees whose age is greater than 25.

```javascript
db.employees.find({ age: { $lt: 25 } })
```

Returns employees whose age is less than 25.

### 23. What is the purpose of the `$in` operator?

**Answer:** The `$in` operator checks whether a field value matches any value from a specified array.

**Example:**

```javascript
db.employees.find({
    city: { $in: ["Pune", "Mumbai", "Delhi"] }
})
```

This retrieves employees whose city is Pune, Mumbai, or Delhi.

### 24. What is an index in MongoDB, and why is it used?

**Answer:** An index is a data structure that improves the speed of data retrieval operations.

Without an appropriate index, MongoDB may need to scan every document in a collection.

**Example:**

```javascript
db.employees.createIndex({ name: 1 })
```

Here, `1` represents ascending order.

### 25. What is the difference between MongoDB Compass and MongoDB Atlas?

**Answer:**

| MongoDB Compass | MongoDB Atlas |
|---|---|
| Graphical user interface (GUI) | Cloud database platform |
| Used to explore and manage databases | Used to host and manage MongoDB databases in the cloud |
| Can connect to local MongoDB servers | Provides managed cloud database services |
| Supports visual query building | Supports cloud deployment, scaling and monitoring |
