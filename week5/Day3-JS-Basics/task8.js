// Count the five English vowels without distinguishing letter case.
function countVowels(value) {
  const matches = value.match(/[aeiou]/gi);
  return matches ? matches.length : 0;
}

const text = "JavaScript";
console.log(`Text: ${text}`);
console.log(`Vowel count: ${countVowels(text)}`);
