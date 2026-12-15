const college = db.getSiblingDB("college");
college.dropDatabase();

college.createCollection("students", {
  validator: {
    $jsonSchema: {
      bsonType: "object",
      required: ["studentId", "name", "email", "department", "year"],
      properties: {
        studentId: { bsonType: "string", pattern: "^S[0-9]{3}$" },
        email: { bsonType: "string", pattern: "@" },
        department: { enum: ["CSE", "ECE", "MECH", "IT", "CIVIL"] },
        year: { bsonType: "number", minimum: 1, maximum: 4 },
        gpa: { bsonType: "number", minimum: 0, maximum: 10 }
      }
    }
  }
});
college.createCollection("courses");
college.createCollection("enrollments");

college.students.insertMany([
  { studentId: "S101", name: { first: "Aarav", last: "Sharma" }, email: "aarav@college.edu", age: 20, department: "CSE", year: 3, gpa: 8.7, skills: ["Python", "MongoDB", "Java"], address: { city: "Bengaluru", state: "Karnataka" }, scholarship: true },
  { studentId: "S102", name: { first: "Diya", last: "Patel" }, email: "diya@college.edu", age: 19, department: "ECE", year: 2, gpa: 7.9, skills: ["C", "Embedded"], address: { city: "Ahmedabad", state: "Gujarat" }, scholarship: false },
  { studentId: "S103", name: { first: "Rohan", last: "Iyer" }, email: "rohan@college.edu", age: 21, department: "CSE", year: 4, gpa: 9.2, skills: ["Java", "Spring", "MongoDB"], address: { city: "Chennai", state: "Tamil Nadu" }, scholarship: true },
  { studentId: "S104", name: { first: "Meera", last: "Nair" }, email: "meera@college.edu", age: 18, department: "MECH", year: 1, gpa: 6.8, skills: ["CAD"], address: { city: "Kochi", state: "Kerala" } },
  { studentId: "S105", name: { first: "Kabir", last: "Singh" }, email: "kabir@college.edu", age: 19, department: "CSE", year: 2, gpa: 5.9, skills: ["Python"], address: { city: "Delhi", state: "Delhi" }, scholarship: false },
  { studentId: "S106", name: { first: "Ananya", last: "Reddy" }, email: "ananya@college.edu", age: 20, department: "IT", year: 3, gpa: 8.1, skills: ["JavaScript", "React", "Node.js"], address: { city: "Hyderabad", state: "Telangana" }, scholarship: true },
  { studentId: "S107", name: { first: "Vikram", last: "Rao" }, email: "vikram@college.edu", age: 22, department: "ECE", year: 4, gpa: 7.2, skills: ["MATLAB", "C"], address: { city: "Bengaluru", state: "Karnataka" }, scholarship: false },
  { studentId: "S108", name: { first: "Sara", last: "Khan" }, email: "sara@college.edu", age: 18, department: "IT", year: 1, gpa: 9.5, skills: ["Python", "SQL"], address: { city: "Mumbai", state: "Maharashtra" }, scholarship: true }
]);

college.courses.insertMany([
  { courseCode: "CS201", title: "Data Structures", department: "CSE", credits: 4, instructor: "Dr. Rao", seats: 60 },
  { courseCode: "CS301", title: "Database Systems", department: "CSE", credits: 4, instructor: "Dr. Menon", seats: 50 },
  { courseCode: "EC201", title: "Digital Electronics", department: "ECE", credits: 3, instructor: "Dr. Gupta", seats: 40 },
  { courseCode: "ME101", title: "Engineering Mechanics", department: "MECH", credits: 3, instructor: "Dr. Thomas", seats: 45 },
  { courseCode: "IT210", title: "Web Technologies", department: "IT", credits: 3, instructor: "Dr. Fernandes", seats: 50 },
  { courseCode: "MA101", title: "Engineering Mathematics", department: "MATH", credits: 4, instructor: "Dr. Bose", seats: 120 }
]);

college.enrollments.insertMany([
  { studentId: "S101", courseCode: "CS301", semester: "2026-ODD", marks: 88, grade: "A" },
  { studentId: "S101", courseCode: "MA101", semester: "2026-ODD", marks: 76, grade: "B" },
  { studentId: "S102", courseCode: "EC201", semester: "2026-ODD", marks: 81, grade: "A" },
  { studentId: "S103", courseCode: "CS301", semester: "2026-ODD", marks: 94, grade: "A+" },
  { studentId: "S103", courseCode: "CS201", semester: "2026-ODD", marks: 85, grade: "A" },
  { studentId: "S104", courseCode: "ME101", semester: "2026-ODD", marks: 67, grade: "C" },
  { studentId: "S104", courseCode: "MA101", semester: "2026-ODD", marks: 58, grade: "D" },
  { studentId: "S105", courseCode: "CS201", semester: "2026-ODD", marks: 49, grade: "F" },
  { studentId: "S106", courseCode: "IT210", semester: "2026-ODD", marks: 90, grade: "A+" },
  { studentId: "S107", courseCode: "EC201", semester: "2026-ODD", marks: 72, grade: "B" },
  { studentId: "S108", courseCode: "IT210", semester: "2026-ODD", marks: 95, grade: "A+" },
  { studentId: "S108", courseCode: "MA101", semester: "2026-ODD", marks: 89, grade: "A" }
]);
