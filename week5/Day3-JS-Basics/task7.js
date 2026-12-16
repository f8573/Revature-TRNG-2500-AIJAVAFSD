// Compute the sum, largest value, and even values in the sample array.
const numbers = [12, 5, 8, 21, 3];
const sum = numbers.reduce((total, value) => total + value, 0);
const largest = Math.max(...numbers);
const evenNumbers = numbers.filter((value) => value % 2 === 0);

console.log(`Numbers: ${numbers.join(", ")}`);
console.log(`Sum: ${sum}`);
console.log(`Largest: ${largest}`);
console.log(`Even numbers: ${evenNumbers.join(", ")}`);
