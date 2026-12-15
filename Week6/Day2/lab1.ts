export {};

let student: [number, string, number] = [101, "Amit", 85];
const [id, name, marks] = student;

console.log("Student ID: " + id);
console.log("Student Name: " + name);
console.log("Marks: " + marks);
console.log("Student Name in Uppercase: " + name.toUpperCase());

// Wrong order fails because each position has a fixed type.
// student = ["Amit", 101, 85];
