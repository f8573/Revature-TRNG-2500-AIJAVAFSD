/* Task 1: JSON round trip. */
function createProduct() {
  return {
    id: 101,
    name: "Notebook",
    price: 4.5,
    inStock: true,
    tags: ["stationery", "school"],
    createdOn: new Date(),
    discount: undefined,
    getLabel: function () {
      return this.name + " ($" + this.price.toFixed(2) + ")";
    }
  };
}

function roundTripProduct(logger) {
  const output = logger || console;
  const product = createProduct();
  const jsonText = JSON.stringify(product);
  output.log("JSON string:", jsonText);

  const parsedProduct = JSON.parse(jsonText);
  output.log("Parsed object:", parsedProduct);

  // JSON omits methods and undefined-valued properties. Date.toJSON converts
  // createdOn to an ISO string, so parsing does not recreate a Date instance.
  return { product: product, jsonText: jsonText, parsedProduct: parsedProduct };
}

if (typeof module === "undefined" || (typeof require !== "undefined" && require.main === module)) {
  roundTripProduct();
}
if (typeof module !== "undefined") {
  module.exports = { createProduct: createProduct, roundTripProduct: roundTripProduct };
}