// Reverse a string by Unicode code point so surrogate pairs stay together.
function reverseString(value) {
  return [...value].reverse().join("");
}

const original = "hello";
console.log(`Original: ${original}`);
console.log(`Reversed: ${reverseString(original)}`);
