/* Task 3: Parse nested order JSON and calculate line items and total. */
const orderJSON = '{"orderId":1042,"customer":{"name":"Ravi","city":"Pune"},"items":[{"item":"Pen","price":20,"qty":5},{"item":"Book","price":350,"qty":2},{"item":"Bag","price":900,"qty":1}]}';

function summarizeOrder(jsonText) {
  const order = JSON.parse(jsonText);
  const multiplicationSign = String.fromCharCode(0x00d7);
  const rupeeSign = String.fromCharCode(0x20b9);
  const itemLines = order.items.map(function (entry) {
    return entry.item + " " + multiplicationSign + " " + entry.qty + " = " + rupeeSign + (entry.price * entry.qty);
  });
  const total = order.items.reduce(function (sum, entry) {
    return sum + entry.price * entry.qty;
  }, 0);
  order.status = "PLACED";
  return { order: order, itemLines: itemLines, total: total };
}

function printOrder(jsonText, logger) {
  const output = logger || console;
  const result = summarizeOrder(jsonText);
  const rupeeSign = String.fromCharCode(0x20b9);
  output.log("Customer:", result.order.customer.name, result.order.customer.city);
  result.itemLines.forEach(function (line) { output.log(line); });
  output.log("Order total:", rupeeSign + result.total);
  output.log(JSON.stringify(result.order, null, 2));
  return result;
}

if (typeof module === "undefined" || (typeof require !== "undefined" && require.main === module)) {
  printOrder(orderJSON);
}
if (typeof module !== "undefined") {
  module.exports = { orderJSON: orderJSON, summarizeOrder: summarizeOrder, printOrder: printOrder };
}