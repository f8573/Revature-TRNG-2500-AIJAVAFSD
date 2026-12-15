export {};

enum Direction {
  Up,
  Down,
  Left,
  Right,
}

enum Priority {
  Low = 1,
  Medium,
  High,
}

enum HttpStatus {
  OK = 200,
  NotFound = 404,
  ServerError = 500,
}

console.log(`1. ${Direction.Up} ${Direction.Down} ${Direction.Left} ${Direction.Right}`);
console.log(`2. ${Priority.Low} ${Priority.Medium} ${Priority.High} | ${HttpStatus.NotFound}`);
console.log(`3. ${Direction[2]}`);
const savedPriority = 3;
console.log(`3. Saved value ${savedPriority} means: ${Priority[savedPriority]}`);

function isUrgent(priority: Priority): boolean {
  return priority >= Priority.High;
}

console.log(`4. ${isUrgent(Priority.Low)} ${isUrgent(Priority.High)}`);
// Type error: a string is not a Priority.
// isUrgent("High");

enum OrderStatus {
  Pending = "PENDING",
  Shipped = "SHIPPED",
  Delivered = "DELIVERED",
}

let status: OrderStatus = OrderStatus.Pending;
status = OrderStatus.Shipped;
console.log(`5. ${status}`);
// Type error: a matching string is still not an OrderStatus member.
// status = "SHIPPED";

function getMessage(s: OrderStatus): string {
  switch (s) {
    case OrderStatus.Pending: return "Your order is being prepared";
    case OrderStatus.Shipped: return "Your order is on the way";
    case OrderStatus.Delivered: return "Your order has arrived";
  }
}

console.log(`6. ${getMessage(OrderStatus.Shipped)}`);
console.log("7.", Object.values(OrderStatus));
console.log("7.", Object.keys(Direction));
console.log("7.", Object.keys(Direction).filter(key => isNaN(Number(key))));

function toOrderStatus(input: string): OrderStatus | undefined {
  return Object.values(OrderStatus).find(value => value === input);
}

console.log(`8. ${toOrderStatus("DELIVERED")} ${toOrderStatus("LOST")}`);

// Choose numeric enums for ordered values such as priorities or numeric codes.
// Choose string enums for readable logs and API values that remain meaningful at runtime.
