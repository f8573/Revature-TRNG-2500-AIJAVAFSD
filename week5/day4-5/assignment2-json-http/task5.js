/* Task 5: Chain Promise-based checkout steps. */
function login(username, delayMs) {
  const delay = typeof delayMs === "number" ? delayMs : 500;
  return new Promise(function (resolve, reject) {
    setTimeout(function () {
      if (typeof username !== "string" || username.trim() === "") {
        reject(new Error("Username cannot be empty."));
        return;
      }
      resolve({ id: 1, name: username.trim() });
    }, delay);
  });
}

function getCart(user, delayMs) {
  const delay = typeof delayMs === "number" ? delayMs : 500;
  return new Promise(function (resolve) {
    setTimeout(function () {
      resolve([
        { item: "Notebook", price: 4.5, quantity: 2 },
        { item: "Pen", price: 1.25, quantity: 3 }
      ]);
    }, delay);
  });
}

function placeOrder(cart, delayMs) {
  const delay = typeof delayMs === "number" ? delayMs : 500;
  return new Promise(function (resolve) {
    setTimeout(function () {
      const itemCount = cart.reduce(function (sum, item) {
        return sum + item.quantity;
      }, 0);
      const total = cart.reduce(function (sum, item) {
        return sum + item.price * item.quantity;
      }, 0);
      resolve("Receipt: " + itemCount + " items, total $" + total.toFixed(2));
    }, delay);
  });
}

function runCheckout(username, logger, delayMs) {
  const output = logger || console;
  const delay = typeof delayMs === "number" ? delayMs : 500;
  return login(username, delay)
    .then(function (user) { return getCart(user, delay); })
    .then(function (cart) { return placeOrder(cart, delay); })
    .then(function (receipt) {
      output.log(receipt);
      return receipt;
    })
    .catch(function (error) {
      output.error("Checkout stopped:", error.message);
      return null;
    });
}

function runCheckoutExamples(logger, delayMs) {
  const output = logger || console;
  const delay = typeof delayMs === "number" ? delayMs : 500;
  output.log("Valid checkout:");
  return runCheckout("Ravi", output, delay)
    .then(function () {
      output.log("Invalid checkout:");
      // An empty username rejects at login, so getCart() and placeOrder() are skipped.
      return runCheckout("", output, delay);
    });
}

if (typeof module === "undefined" || (typeof require !== "undefined" && require.main === module)) {
  runCheckoutExamples();
}
if (typeof module !== "undefined") {
  module.exports = {
    login: login,
    getCart: getCart,
    placeOrder: placeOrder,
    runCheckout: runCheckout,
    runCheckoutExamples: runCheckoutExamples
  };
}