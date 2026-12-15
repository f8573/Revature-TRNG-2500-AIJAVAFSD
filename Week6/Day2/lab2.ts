export {};

interface Product {
  id: number;
  name: string;
  price: number;
  category: string;
}

type ProductKeys = keyof Product;

const laptop: Product = { id: 1, name: "Laptop", price: 55000, category: "Electronics" };

function displayProductProperty<K extends ProductKeys>(product: Product, key: K): Product[K] {
  console.log("Product Property: " + key);
  console.log("Value: " + product[key]);
  return product[key];
}

displayProductProperty(laptop, "name");
console.log();
displayProductProperty(laptop, "price");

// "brand" is not a key of Product.
// displayProductProperty(laptop, "brand");
