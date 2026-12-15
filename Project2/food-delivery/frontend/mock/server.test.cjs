const { test, before, after } = require("node:test");
const assert = require("node:assert/strict");
const { createMockServer } = require("./server.cjs");

let server;
let base;
before(async () => {
  await new Promise(resolve => {
    server = createMockServer().listen(0, "127.0.0.1", resolve);
  });
  base = "http://127.0.0.1:" + server.address().port;
});
after(async () => {
  await new Promise((resolve, reject) => server.close(error => error ? reject(error) : resolve()));
});

test("serves restaurants, details and restaurant dishes", async () => {
  const restaurants = await (await fetch(base + "/restaurants")).json();
  assert.equal(restaurants.length, 3);
  const restaurant = await (await fetch(base + "/restaurants/1")).json();
  assert.equal(restaurant.name, "Spice Garden");
  const dishes = await (await fetch(base + "/dishes?restaurantId=1")).json();
  assert.equal(dishes.length, 2);
  assert.ok(dishes.every(dish => dish.restaurantId === 1));
});

test("returns a dish and reports missing resources", async () => {
  const dish = await (await fetch(base + "/dishes/1")).json();
  assert.equal(dish.name, "Paneer Tikka");
  assert.equal((await fetch(base + "/dishes/999")).status, 404);
});

test("accepts demo credentials and rejects invalid ones without exposing passwords", async () => {
  const login = password => fetch(base + "/auth/login", {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify({ email: "demo@example.com", password })
  });
  const success = await login("demo1234");
  assert.equal(success.status, 200);
  const session = await success.json();
  assert.equal(session.user.email, "demo@example.com");
  assert.equal(session.user.password, undefined);
  assert.equal((await login("wrong")).status, 401);
  assert.equal((await fetch(base + "/users")).status, 404);
  assert.equal((await fetch(base + "/db")).status, 404);
});
