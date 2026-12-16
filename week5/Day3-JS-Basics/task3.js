// Find the largest of three sample values using if...else statements.
const firstNumber = 14;
const secondNumber = 27;
const thirdNumber = 19;
let largestNumber;

if (firstNumber >= secondNumber && firstNumber >= thirdNumber) {
  largestNumber = firstNumber;
} else if (secondNumber >= firstNumber && secondNumber >= thirdNumber) {
  largestNumber = secondNumber;
} else {
  largestNumber = thirdNumber;
}

console.log(`Largest number: ${largestNumber}`);
