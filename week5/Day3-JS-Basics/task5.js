// Return the factorial of a non-negative integer using a loop.
function factorial(n) {
  if (!Number.isInteger(n) || n < 0) {
    throw new RangeError("Factorial requires a non-negative integer.");
  }

  let result = 1;
  for (let factor = 2; factor <= n; factor += 1) {
    result *= factor;
  }
  return result;
}

const number = 5;
console.log(`${number}! = ${factorial(number)}`);
