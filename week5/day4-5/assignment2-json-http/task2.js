/* Task 2: Validate JSON text with JSON.parse(). */
function isValidJSON(text, logger) {
  const output = logger || console;
  try {
    JSON.parse(text);
    return true;
  } catch (error) {
    output.error("Invalid JSON:", error.message);
    return false;
  }
}

const samples = [
  '{"name": "Asha", "age": 25}',
  // Invalid: JSON strings and property names must use double quotes.
  "{'name': 'Asha'}",
  // Invalid: JSON does not allow a trailing comma after the final property.
  '{"name": "Asha", "age": 25,}',
  '[1, 2, 3]',
  // Invalid: every object property name must be quoted.
  '{name: "Asha"}'
];

function checkJSONSamples(logger) {
  const output = logger || console;
  return samples.map(function (text) {
    const valid = isValidJSON(text, output);
    output.log((valid ? "Valid: " : "Invalid: ") + text);
    return { text: text, valid: valid };
  });
}

if (typeof module === "undefined" || (typeof require !== "undefined" && require.main === module)) {
  checkJSONSamples();
}
if (typeof module !== "undefined") {
  module.exports = { isValidJSON: isValidJSON, checkJSONSamples: checkJSONSamples, samples: samples };
}