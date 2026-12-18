/* Task 4: Check stock asynchronously with a Promise. */
const stock = { pen: 10, book: 3, bag: 0 };

function checkStock(item, qty, delayMs) {
  const delay = typeof delayMs === "number" ? delayMs : 1000;
  return new Promise(function (resolve, reject) {
    setTimeout(function () {
      const key = String(item).toLowerCase();
      if (!Number.isInteger(qty) || qty <= 0) {
        reject(new Error("Quantity must be a positive whole number."));
      } else if (!Object.prototype.hasOwnProperty.call(stock, key) || stock[key] < qty) {
        reject(new Error("Out of stock: " + item));
      } else {
        resolve(qty + " " + item + "(s) available");
      }
    }, delay);
  });
}

function runStockChecks(logger) {
  const output = logger || console;
  output.log("Checking stock...");
  // Each result arrives after the one-second timer. Finally runs after either
  // a resolution or rejection; equal-delay timers report in call order.
  return Promise.all([
    checkStock("pen", 2).then(function (message) {
      output.log(message);
    }).catch(function (error) {
      output.error(error.message);
    }).finally(function () {
      output.log("Stock check complete");
    }),
    checkStock("book", 4).then(function (message) {
      output.log(message);
    }).catch(function (error) {
      output.error(error.message);
    }).finally(function () {
      output.log("Stock check complete");
    }),
    checkStock("bag", 1).then(function (message) {
      output.log(message);
    }).catch(function (error) {
      output.error(error.message);
    }).finally(function () {
      output.log("Stock check complete");
    })
  ]);
}

if (typeof module === "undefined" || (typeof require !== "undefined" && require.main === module)) {
  runStockChecks();
}
if (typeof module !== "undefined") {
  module.exports = { stock: stock, checkStock: checkStock, runStockChecks: runStockChecks };
}