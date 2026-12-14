export {};

class Book {
  title: string;
  author: string;

  constructor(title: string, author: string) {
    this.title = title;
    this.author = author;
  }

  getInfo(): string {
    return `${this.title} by ${this.author}`;
  }
}

const book = new Book("TypeScript Basics", "Asha");
console.log(`1. ${book.getInfo()}`);

class LibraryMember {
  readonly memberId: string;
  private borrowedCount = 0;

  constructor(memberId: string) {
    this.memberId = memberId;
  }

  borrow(): void {
    if (this.borrowedCount >= 3) {
      console.log("2. Limit reached: you can borrow only 3 books");
      return;
    }

    this.borrowedCount += 1;
  }

  getBorrowedCount(): number {
    return this.borrowedCount;
  }
}

const member = new LibraryMember("M-101");
member.borrow();
member.borrow();
member.borrow();
member.borrow();
console.log(`2. ${member.memberId} has borrowed ${member.getBorrowedCount()}`);

// Type error example: readonly properties cannot be reassigned.
// member.memberId = "M-102";
// Type error example: private properties cannot be read outside the class.
// console.log(member.borrowedCount);

class Laptop {
  constructor(
    public brand: string,
    private price: number,
  ) {}

  priceAfterDiscount(percent: number): number {
    return this.price * (1 - percent / 100);
  }
}

const laptop = new Laptop("Dell", 50000);
console.log(`3. ${laptop.brand} after 10% discount: ${laptop.priceAfterDiscount(10)}`);

class Result {
  private _score = 0;

  set score(value: number) {
    if (value < 0 || value > 100) {
      console.log(`4. Invalid score: ${value}`);
      return;
    }

    this._score = value;
  }

  get grade(): string {
    if (this._score >= 90) return "A";
    if (this._score >= 75) return "B";
    if (this._score >= 50) return "C";
    return "F";
  }
}

const result = new Result();
result.score = 120;
result.score = 82;
console.log(`4. Grade: ${result.grade}`);

class IdGenerator {
  static nextId = 1;

  static generate(): string {
    const id = this.nextId;
    this.nextId += 1;
    return `EMP-${id}`;
  }
}

console.log(`5. ${IdGenerator.generate()} ${IdGenerator.generate()} ${IdGenerator.generate()}`);

class Employee {
  constructor(public name: string, public salary: number) {}

  describe(): string {
    return `${this.name} earns ₹${this.salary}`;
  }
}

class Manager extends Employee {
  constructor(name: string, salary: number, public teamSize: number) {
    super(name, salary);
  }

  override describe(): string {
    return `${super.describe()} and manages ${this.teamSize} people`;
  }
}

const employee = new Employee("Ravi", 40000);
const manager = new Manager("Meera", 90000, 5);
console.log(`6. ${employee.describe()}`);
console.log(`6. ${manager.describe()}`);

abstract class Vehicle {
  constructor(public name: string) {}

  abstract wheels(): number;

  info(): string {
    return `${this.name} has ${this.wheels()} wheels`;
  }
}

class Car extends Vehicle {
  wheels(): number {
    return 4;
  }
}

class Bike extends Vehicle {
  wheels(): number {
    return 2;
  }
}

const vehicles: Vehicle[] = [new Car("Swift"), new Bike("Pulsar")];
for (const vehicle of vehicles) {
  console.log(`7. ${vehicle.info()}`);
}

// Type error example: an abstract class cannot be instantiated.
// new Vehicle("Test");

interface Payable {
  pay(amount: number): string;
}

class UpiPayment implements Payable {
  constructor(private upiId: string) {}

  pay(amount: number): string {
    return `Paid ₹${amount} using UPI (${this.upiId})`;
  }
}

class CardPayment implements Payable {
  constructor(private lastFourDigits: string) {}

  pay(amount: number): string {
    return `Paid ₹${amount} using card ending ${this.lastFourDigits}`;
  }
}

const payments: Payable[] = [new UpiPayment("asha@okbank"), new CardPayment("4321")];
for (const payment of payments) {
  console.log(`8. ${payment.pay(500)}`);
}

// An abstract class can contain fields, a constructor, and implemented methods;
// an interface describes a contract without providing instance implementations.
// A class can extend one class but can implement multiple interfaces.
