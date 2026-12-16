// Store a student's details and calculate the average of three marks.
const student = {
  name: "Asha",
  rollNo: 101,
  marks: [85, 92, 78],
  getAverage() {
    const total = this.marks.reduce((sum, mark) => sum + mark, 0);
    return total / this.marks.length;
  },
};

console.log(`Name: ${student.name}`);
console.log(`Roll number: ${student.rollNo}`);
console.log(`Marks: ${student.marks.join(", ")}`);
console.log(`Average: ${student.getAverage().toFixed(2)}`);
