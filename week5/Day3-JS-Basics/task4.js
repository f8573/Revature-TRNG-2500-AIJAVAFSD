// Assign a letter grade to a sample mark from 0 through 100.
const marks = 82;
let grade;

if (marks < 0 || marks > 100) {
  throw new RangeError("Marks must be between 0 and 100.");
} else if (marks >= 90) {
  grade = "A";
} else if (marks >= 75) {
  grade = "B";
} else if (marks >= 50) {
  grade = "C";
} else {
  grade = "Fail";
}

console.log(`Marks: ${marks}`);
console.log(`Grade: ${grade}`);
