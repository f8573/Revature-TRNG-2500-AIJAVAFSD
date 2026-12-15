# MongoDB Assignment Online Store Database

These answers use the eight products and ten orders supplied in the assignment. The answers were executed against the local MongoDB fixture; MongoDB-generated `_id` values vary, so the queries omit `_id` where it is not needed. See [`MongoDB_Execution_Results.md`](MongoDB_Execution_Results.md) and the full output in `scripts/online-store-run.txt` and `scripts/college-lab-run.txt`.

## Section A — Product catalog

### 1. Electronics products

```javascript
db.products.find({ category: "Electronics" }, { _id: 0 })
```

Expected product IDs: `P101`, `P102`, `P107`.

### 2. Full Yoga Mat details

```javascript
db.products.findOne({ productId: "P105" }, { _id: 0 })
```

```json
{
  "productId": "P105", "name": "Yoga Mat", "category": "Sports",
  "brand": "ZenFit", "price": 19.99, "stock": 200,
  "tags": ["fitness"], "rating": 4.1
}
```

`onSale` is absent by design.

### 3. Name and price list

```javascript
db.products.find({}, { _id: 0, name: 1, price: 1 })
```

### 4. Products priced above $50

```javascript
db.products.find({ price: { $gt: 50 } }, { _id: 0, productId: 1, name: 1, price: 1 })
```

Expected: Mechanical Keyboard ($89.99) and Running Shoes ($120.00).

### 5. Products with fewer than 50 units

```javascript
db.products.find({ stock: { $lt: 50 } }, { _id: 0, productId: 1, name: 1, stock: 1 })
```

Expected: Coffee Maker (35), Running Shoes (0), and Blender (20).

### 6. Kitchen products under $40

```javascript
db.products.find({ category: "Kitchen", price: { $lt: 40 } }, { _id: 0, productId: 1, name: 1, price: 1 })
```

Expected: Blender, $34.50.

## Section B — Orders

### 1. California orders

```javascript
db.orders.find({ "shippingAddress.state": "CA" }, { _id: 0, orderId: 1, customer: 1, shippingAddress: 1 })
```

Expected order IDs: `O1002` and `O1008`.

### 2. Delivered orders

```javascript
db.orders.find({ status: "Delivered" }, { _id: 0, orderId: 1, status: 1 })
```

Expected order IDs: `O1001`, `O1004`, `O1006`, and `O1009`.

### 3. PayPal orders

```javascript
db.orders.find({ paymentMethod: "PayPal" }, { _id: 0, orderId: 1, paymentMethod: 1 })
```

Expected order IDs: `O1002`, `O1006`, and `O1008`.

### 4. Texas or Florida orders

```javascript
db.orders.find({ "shippingAddress.state": { $in: ["TX", "FL"] } }, { _id: 0, orderId: 1, "shippingAddress.state": 1 })
```

Actual fixture result: `O1004` (TX), `O1006` (TX), and `O1007` (FL). The supplied expected list omitted O1006.

### 5. Pending orders or orders over $100

```javascript
db.orders.find({ $or: [{ status: "Pending" }, { total: { $gt: 100 } }] }, { _id: 0, orderId: 1, status: 1, total: 1 })
```

Expected: `O1003` (Pending), `O1008` (Pending), and `O1009` ($179.98).

### 6. Count orders with quantity of at least two

```javascript
db.orders.countDocuments({ quantity: { $gte: 2 } })
```

Expected result: `6`.

## Section C — Search and website requests

### 1. Products tagged outdoor

```javascript
db.products.find({ tags: "outdoor" }, { _id: 0, productId: 1, name: 1, tags: 1 })
```

Expected: Running Shoes (`P104`) and Water Bottle (`P108`).

### 2. Products tagged both coffee and appliance

```javascript
db.products.find({ tags: { $all: ["coffee", "appliance"] } }, { _id: 0, productId: 1, name: 1, tags: 1 })
```

Expected: Coffee Maker (`P103`).

### 3. Most expensive product

```javascript
db.products.find({}, { _id: 0, productId: 1, name: 1, price: 1 }).sort({ price: -1 }).limit(1)
```

Expected: Running Shoes (`P104`), $120.00.

### 4. Unique destination states

```javascript
db.orders.distinct("shippingAddress.state").sort()
```

Expected: `["CA", "CO", "FL", "IL", "MA", "NY", "TX", "WA"]`.

## Section D — Catalog maintenance

Run each step once, in order, after loading the original fixture.

### 1. Add the Desk Lamp and count products

```javascript
db.products.insertOne({
  productId: "P120", name: "Desk Lamp", category: "Home", brand: "BrightLite",
  price: 29.99, stock: 40, tags: ["lighting"], rating: 4.3, onSale: false
})
db.products.countDocuments()
```

Expected: insert acknowledged; product count is `9`. The generated `_id` is different on each fresh database.

### 2. Update the Desk Lamp price

```javascript
db.products.updateOne({ productId: "P120" }, { $set: { price: 24.99 } })
```

Expected on the first run: `matchedCount: 1`, `modifiedCount: 1`.

### 3. Add the office tag

```javascript
db.products.updateOne({ productId: "P120" }, { $addToSet: { tags: "office" } })
```

Expected on the first run: `matchedCount: 1`, `modifiedCount: 1`.

### 4. Reduce Desk Lamp stock by five

```javascript
db.products.updateOne({ productId: "P120" }, { $inc: { stock: -5 } })
db.products.findOne({ productId: "P120" }, { _id: 0, stock: 1 })
```

Expected stock: `35`.

### 5. Remove the discontinued Desk Lamp and count products

```javascript
db.products.deleteOne({ productId: "P120" })
db.products.countDocuments()
```

Expected: `deletedCount: 1`; product count returns to `8`.

### 6. Mark every Sports product as free shipping

```javascript
db.products.updateMany({ category: "Sports" }, { $set: { freeShipping: true } })
```

Expected on the first run: `matchedCount: 3`, `modifiedCount: 3` (`P104`, `P105`, and `P108`).

### 7. Try to insert an invalid negative-price product

```javascript
db.products.insertOne({
  productId: "P121", name: "Phone Case", category: "Electronics",
  brand: "CaseCo", price: -5, stock: 10, tags: ["phone"], rating: 4.0
})
```

Expected: MongoDB rejects the insert with document validation error code `121`. The collection validator requires a nonnegative numeric price, so `P121` is not inserted.

## Section E — Management reports

### 1. Count Electronics products

```javascript
db.products.countDocuments({ category: "Electronics" })
```

Expected result: `3`.

### 2. Products from highest rating to lowest

```javascript
db.products.find({}, { _id: 0, name: 1, rating: 1 }).sort({ rating: -1 })
```

Expected order: Water Bottle 4.8; Mechanical Keyboard 4.7; Running Shoes 4.6; Wireless Mouse 4.5; USB-C Charger 4.4; Coffee Maker 4.2; Yoga Mat 4.1; Blender 3.9.

### 3. Three cheapest products

```javascript
db.products.find({}, { _id: 0, name: 1, price: 1 }).sort({ price: 1 }).limit(3)
```

Expected: Water Bottle $12.99, USB-C Charger $15.99, Yoga Mat $19.99.

### 4. Order counts by status, most common first

```javascript
db.orders.aggregate([
  { $group: { _id: "$status", count: { $sum: 1 } } },
  { $sort: { count: -1, _id: 1 } }
])
```

Expected: Delivered `4`, Shipped `3`, Pending `2`, Cancelled `1`.
