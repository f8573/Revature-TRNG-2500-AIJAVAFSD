const shop = db.getSiblingDB("shop");

shop.createCollection("products", {
  validator: {
    $jsonSchema: {
      bsonType: "object",
      required: ["productId", "name", "category", "price", "stock"],
      properties: {
        productId: { bsonType: "string", pattern: "^P[0-9]{3}$" },
        category: { enum: ["Electronics", "Kitchen", "Sports", "Home"] },
        price: { bsonType: "number", minimum: 0 },
        stock: { bsonType: "number", minimum: 0 }
      }
    }
  }
});
shop.createCollection("orders");

shop.products.insertMany([
  { productId: "P101", name: "Wireless Mouse", category: "Electronics", brand: "TechNova", price: 25.99, stock: 150, tags: ["wireless", "computer"], rating: 4.5, onSale: true },
  { productId: "P102", name: "Mechanical Keyboard", category: "Electronics", brand: "KeyPro", price: 89.99, stock: 60, tags: ["computer", "gaming"], rating: 4.7, onSale: false },
  { productId: "P103", name: "Coffee Maker", category: "Kitchen", brand: "BrewMaster", price: 49.99, stock: 35, tags: ["coffee", "appliance"], rating: 4.2, onSale: true },
  { productId: "P104", name: "Running Shoes", category: "Sports", brand: "StrideX", price: 120.00, stock: 0, tags: ["shoes", "outdoor"], rating: 4.6, onSale: false },
  { productId: "P105", name: "Yoga Mat", category: "Sports", brand: "ZenFit", price: 19.99, stock: 200, tags: ["fitness"], rating: 4.1 },
  { productId: "P106", name: "Blender", category: "Kitchen", brand: "MixMaster", price: 34.50, stock: 20, tags: ["appliance", "smoothie"], rating: 3.9, onSale: false },
  { productId: "P107", name: "USB-C Charger", category: "Electronics", brand: "VoltEdge", price: 15.99, stock: 300, tags: ["charger", "phone"], rating: 4.4, onSale: true },
  { productId: "P108", name: "Water Bottle", category: "Sports", brand: "AquaPeak", price: 12.99, stock: 80, tags: ["outdoor", "fitness"], rating: 4.8, onSale: true }
]);

shop.orders.insertMany([
  { orderId: "O1001", customer: { name: "John Smith", email: "john.smith@example.com" }, shippingAddress: { street: "350 5th Ave", city: "New York", state: "NY", zip: "10118" }, productId: "P101", quantity: 2, total: 51.98, status: "Delivered", paymentMethod: "Credit Card" },
  { orderId: "O1002", customer: { name: "Emily Johnson", email: "emily.j@example.com" }, shippingAddress: { street: "200 N Spring St", city: "Los Angeles", state: "CA", zip: "90012" }, productId: "P103", quantity: 1, total: 49.99, status: "Shipped", paymentMethod: "PayPal" },
  { orderId: "O1003", customer: { name: "Michael Brown", email: "m.brown@example.com" }, shippingAddress: { street: "233 S Wacker Dr", city: "Chicago", state: "IL", zip: "60606" }, productId: "P102", quantity: 1, total: 89.99, status: "Pending", paymentMethod: "Credit Card" },
  { orderId: "O1004", customer: { name: "Sarah Davis", email: "sarah.d@example.com" }, shippingAddress: { street: "901 Bagby St", city: "Houston", state: "TX", zip: "77002" }, productId: "P105", quantity: 3, total: 59.97, status: "Delivered", paymentMethod: "Debit Card" },
  { orderId: "O1005", customer: { name: "David Wilson", email: "d.wilson@example.com" }, shippingAddress: { street: "400 Broad St", city: "Seattle", state: "WA", zip: "98109" }, productId: "P107", quantity: 4, total: 63.96, status: "Cancelled", paymentMethod: "Credit Card" },
  { orderId: "O1006", customer: { name: "Jessica Miller", email: "jess.m@example.com" }, shippingAddress: { street: "1100 Congress Ave", city: "Austin", state: "TX", zip: "78701" }, productId: "P108", quantity: 2, total: 25.98, status: "Delivered", paymentMethod: "PayPal" },
  { orderId: "O1007", customer: { name: "Daniel Garcia", email: "dan.garcia@example.com" }, shippingAddress: { street: "3251 S Miami Ave", city: "Miami", state: "FL", zip: "33129" }, productId: "P106", quantity: 1, total: 34.50, status: "Shipped", paymentMethod: "Debit Card" },
  { orderId: "O1008", customer: { name: "Ashley Martinez", email: "ashley.m@example.com" }, shippingAddress: { street: "1 Dr Carlton B Goodlett Pl", city: "San Francisco", state: "CA", zip: "94102" }, productId: "P101", quantity: 1, total: 25.99, status: "Pending", paymentMethod: "PayPal" },
  { orderId: "O1009", customer: { name: "James Anderson", email: "j.anderson@example.com" }, shippingAddress: { street: "1 City Hall Sq", city: "Boston", state: "MA", zip: "02201" }, productId: "P102", quantity: 2, total: 179.98, status: "Delivered", paymentMethod: "Credit Card" },
  { orderId: "O1010", customer: { name: "Olivia Taylor", email: "olivia.t@example.com" }, shippingAddress: { street: "1437 Bannock St", city: "Denver", state: "CO", zip: "80202" }, productId: "P103", quantity: 2, total: 99.98, status: "Shipped", paymentMethod: "Credit Card" }
]);
