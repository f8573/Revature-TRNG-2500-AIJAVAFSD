// Model a permanent employee as a specialized employee using inheritance.
class Employee {
  constructor(name, id, salary) {
    this.name = name;
    this.id = id;
    this.salary = salary;
  }

  displayDetails() {
    console.log(`Employee: ${this.name} (ID: ${this.id})`);
    console.log(`Salary: $${this.salary.toFixed(2)}`);
  }
}

class PermanentEmployee extends Employee {
  constructor(name, id, salary, bonus) {
    super(name, id, salary);
    this.bonus = bonus;
  }

  displayDetails() {
    console.log(`Permanent employee: ${this.name} (ID: ${this.id})`);
    console.log(`Salary: $${this.salary.toFixed(2)}`);
    console.log(`Bonus: $${this.bonus.toFixed(2)}`);
    console.log(`Total salary: $${(this.salary + this.bonus).toFixed(2)}`);
  }
}

const employee = new Employee("Jordan Lee", "E-101", 50000);
const permanentEmployee = new PermanentEmployee("Riley Chen", "E-202", 60000, 5000);

employee.displayDetails();
console.log("");
permanentEmployee.displayDetails();
