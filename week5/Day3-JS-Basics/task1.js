// Calculate simple interest and the total amount for a sample investment.
function calculateSimpleInterest(principal, ratePercent, timeYears) {
  return (principal * ratePercent * timeYears) / 100;
}

const principal = 1000;
const ratePercent = 5;
const timeYears = 2;
const simpleInterest = calculateSimpleInterest(principal, ratePercent, timeYears);
const totalAmount = principal + simpleInterest;

console.log(`Simple interest: $${simpleInterest.toFixed(2)}`);
console.log(`Total amount: $${totalAmount.toFixed(2)}`);
