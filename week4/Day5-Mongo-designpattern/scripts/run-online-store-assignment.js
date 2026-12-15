const shop = db.getSiblingDB("shop");

// Reset only the lab's temporary exercise changes so repeated runs match the original fixture.
shop.products.deleteMany({ productId: { $in: ["P120", "P121"] } });
shop.products.updateMany({ category: "Sports" }, { $unset: { freeShipping: "" } });

function show(label, value) {
  print("\n" + label);
  printjson(value);
}

show("A1 Electronics", shop.products.find({ category: "Electronics" }, { _id: 0, productId: 1, name: 1 }).toArray());
show("A2 Yoga Mat", shop.products.findOne({ productId: "P105" }, { _id: 0 }));
show("A3 Name and price", shop.products.find({}, { _id: 0, name: 1, price: 1 }).sort({ name: 1 }).toArray());
show("A4 Price above 50", shop.products.find({ price: { $gt: 50 } }, { _id: 0, productId: 1, name: 1, price: 1 }).toArray());
show("A5 Stock below 50", shop.products.find({ stock: { $lt: 50 } }, { _id: 0, productId: 1, name: 1, stock: 1 }).toArray());
show("A6 Kitchen under 40", shop.products.find({ category: "Kitchen", price: { $lt: 40 } }, { _id: 0, productId: 1, name: 1, price: 1 }).toArray());

show("B1 California orders", shop.orders.find({ "shippingAddress.state": "CA" }, { _id: 0, orderId: 1 }).toArray());
show("B2 Delivered orders", shop.orders.find({ status: "Delivered" }, { _id: 0, orderId: 1 }).toArray());
show("B3 PayPal orders", shop.orders.find({ paymentMethod: "PayPal" }, { _id: 0, orderId: 1 }).toArray());
show("B4 Texas or Florida", shop.orders.find({ "shippingAddress.state": { $in: ["TX", "FL"] } }, { _id: 0, orderId: 1, "shippingAddress.state": 1 }).toArray());
show("B5 Pending or over 100", shop.orders.find({ $or: [{ status: "Pending" }, { total: { $gt: 100 } }] }, { _id: 0, orderId: 1, status: 1, total: 1 }).toArray());
show("B6 Quantity at least two", shop.orders.countDocuments({ quantity: { $gte: 2 } }));

show("C1 Outdoor tag", shop.products.find({ tags: "outdoor" }, { _id: 0, productId: 1, name: 1 }).toArray());
show("C2 Coffee and appliance tags", shop.products.find({ tags: { $all: ["coffee", "appliance"] } }, { _id: 0, productId: 1, name: 1 }).toArray());
show("C3 Most expensive", shop.products.find({}, { _id: 0, productId: 1, name: 1, price: 1 }).sort({ price: -1 }).limit(1).toArray());
show("C4 Distinct states", shop.orders.distinct("shippingAddress.state").sort());

show("D1 Insert Desk Lamp", shop.products.insertOne({ productId: "P120", name: "Desk Lamp", category: "Home", brand: "BrightLite", price: 29.99, stock: 40, tags: ["lighting"], rating: 4.3, onSale: false }));
show("D1 Product count", shop.products.countDocuments());
show("D2 Change Desk Lamp price", shop.products.updateOne({ productId: "P120" }, { $set: { price: 24.99 } }));
show("D3 Add office tag", shop.products.updateOne({ productId: "P120" }, { $addToSet: { tags: "office" } }));
show("D4 Reduce stock", shop.products.updateOne({ productId: "P120" }, { $inc: { stock: -5 } }));
show("D4 Desk Lamp after updates", shop.products.findOne({ productId: "P120" }, { _id: 0 }));
show("D5 Delete Desk Lamp", shop.products.deleteOne({ productId: "P120" }));
show("D5 Product count", shop.products.countDocuments());
show("D6 Sports free shipping", shop.products.updateMany({ category: "Sports" }, { $set: { freeShipping: true } }));
try {
  shop.products.insertOne({ productId: "P121", name: "Phone Case", category: "Electronics", brand: "CaseCo", price: -5, stock: 10, tags: ["phone"], rating: 4.0 });
  show("D7 Invalid negative price", "Unexpectedly accepted");
} catch (error) {
  show("D7 Invalid negative price rejected", { code: error.code, message: error.message });
}

show("E1 Electronics count", shop.products.countDocuments({ category: "Electronics" }));
show("E2 Rating descending", shop.products.find({}, { _id: 0, name: 1, rating: 1 }).sort({ rating: -1 }).toArray());
show("E3 Three cheapest", shop.products.find({}, { _id: 0, name: 1, price: 1 }).sort({ price: 1 }).limit(3).toArray());
show("E4 Order counts by status", shop.orders.aggregate([
  { $group: { _id: "$status", count: { $sum: 1 } } },
  { $sort: { count: -1, _id: 1 } }
]).toArray());
