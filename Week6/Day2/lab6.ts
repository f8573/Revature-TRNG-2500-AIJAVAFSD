export {};

function log<This, Args extends unknown[], Result>(
  originalMethod: (this: This, ...args: Args) => Result,
  context: ClassMethodDecoratorContext<This, (this: This, ...args: Args) => Result>
) {
  const methodName = String(context.name);
  return function (this: This, ...args: Args): Result {
    console.log("Calling " + methodName + " with arguments: " + args.join(", "));
    const result = originalMethod.call(this, ...args);
    console.log("Result: " + result);
    return result;
  };
}

class Calculator {
  @log
  add(a: number, b: number): number {
    return a + b;
  }

  @log
  multiply(a: number, b: number): number {
    return a * b;
  }
}

const calc = new Calculator();
calc.add(10, 20);
console.log();
calc.multiply(4, 5);
