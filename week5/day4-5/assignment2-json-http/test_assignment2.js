const assert = require("node:assert/strict");

class FakeElement {
  constructor(tagName) {
    this.tagName = tagName;
    this.children = [];
    this.textContent = "";
    this.className = "";
    this.value = "";
    this.listeners = {};
  }
  append(...elements) {
    this.children.push(...elements);
  }
  appendChild(element) {
    this.children.push(element);
    return element;
  }
  replaceChildren(...elements) {
    this.children = [];
    this.textContent = "";
    this.append(...elements);
  }
  addEventListener(name, callback) {
    this.listeners[name] = callback;
  }
}

const elements = new Map();
global.document = {
  createElement: function (tagName) { return new FakeElement(tagName); },
  getElementById: function (id) {
    if (!elements.has(id)) {
      elements.set(id, new FakeElement("div"));
    }
    return elements.get(id);
  }
};

const task1 = require("./task1.js");
const task2 = require("./task2.js");
const task3 = require("./task3.js");
const task4 = require("./task4.js");
const task5 = require("./task5.js");
const task6 = require("./task6.js");
const task7 = require("./task7.js");
const task8 = require("./task8.js");
const task9 = require("./task9.js");
const task10 = require("./task10.js");

const silentLogger = { log: function () {}, error: function () {} };

function textContent(element) {
  return element.textContent + element.children.map(textContent).join(" ");
}

async function testTasks1To5() {
  const productResult = task1.roundTripProduct(silentLogger);
  assert.equal(productResult.parsedProduct.name, "Notebook");
  assert.equal(productResult.parsedProduct.createdOn, productResult.product.createdOn.toJSON());
  assert.equal(Object.prototype.hasOwnProperty.call(productResult.parsedProduct, "discount"), false);
  assert.equal(Object.prototype.hasOwnProperty.call(productResult.parsedProduct, "getLabel"), false);
  assert.equal(productResult.product.getLabel(), "Notebook ($4.50)");

  const invalidMessages = [];
  const jsonLogger = { log: function () {}, error: function () { invalidMessages.push(Array.from(arguments).join(" ")); } };
  assert.equal(task2.isValidJSON('{"name":"Asha","age":25}', jsonLogger), true);
  assert.equal(task2.isValidJSON("[1,2,3]", jsonLogger), true);
  assert.equal(task2.isValidJSON("{'name':'Asha'}", jsonLogger), false);
  assert.equal(task2.isValidJSON('{"name":"Asha",}', jsonLogger), false);
  assert.equal(task2.isValidJSON('{name:"Asha"}', jsonLogger), false);
  assert.equal(invalidMessages.length, 3);

  const order = task3.summarizeOrder(task3.orderJSON);
  assert.equal(order.order.customer.city, "Pune");
  assert.equal(order.total, 1700);
  assert.equal(order.order.status, "PLACED");
  assert.equal(order.itemLines[0], "Pen " + String.fromCharCode(0x00d7) + " 5 = " + String.fromCharCode(0x20b9) + "100");

  assert.equal(await task4.checkStock("pen", 2, 0), "2 pen(s) available");
  await assert.rejects(task4.checkStock("book", 4, 0), /Out of stock: book/);
  await assert.rejects(task4.checkStock("bag", 1, 0), /Out of stock: bag/);

  const receipt = await task5.runCheckout("Ravi", silentLogger, 0);
  assert.equal(receipt, "Receipt: 5 items, total $12.75");
  assert.equal(await task5.runCheckout(" ", silentLogger, 0), null);
  const checkoutMessages = [];
  const checkoutLogger = {
    log: function () { checkoutMessages.push(Array.from(arguments).join(" ")); },
    error: function () { checkoutMessages.push(Array.from(arguments).join(" ")); }
  };
  await task5.runCheckoutExamples(checkoutLogger, 0);
  assert.equal(checkoutMessages[0], "Valid checkout:");
  assert.match(checkoutMessages[1], /Receipt: 5 items/);
  assert.equal(checkoutMessages[2], "Invalid checkout:");
  assert.match(checkoutMessages[3], /Username cannot be empty/);
  assert.equal(checkoutMessages.filter(function (message) { return /Receipt/.test(message); }).length, 1);
}

async function testTasks6To9() {
  const users = [{ name: "Asha", email: "asha@example.test", address: { city: "Pune" } }];
  const usersTarget = new FakeElement("div");
  const loadedUsers = await task6.loadUsers(function (url) {
    assert.equal(url, task6.USERS_URL);
    return Promise.resolve({ ok: true, json: function () { return Promise.resolve(users); } });
  }, usersTarget);
  assert.equal(loadedUsers.length, 1);
  assert.match(textContent(usersTarget), /asha@example\.test/);
  assert.match(textContent(usersTarget), /Pune/);
  const failedUsers = new FakeElement("div");
  await task6.loadUsers(function () {
    return Promise.reject(new Error("offline"));
  }, failedUsers);
  assert.match(failedUsers.textContent, /Unable to load users: offline/);

  const postTarget = new FakeElement("div");
  const post = { id: 1, title: "Post title", body: "Post body" };
  assert.equal((await task7.showPost(1, postTarget, function () {
    return Promise.resolve({ ok: true, json: function () { return Promise.resolve(post); } });
  })).title, "Post title");
  assert.match(textContent(postTarget), /Post body/);
  const missingPost = new FakeElement("div");
  await task7.showPost(999, missingPost, function () {
    return Promise.resolve({ ok: false, status: 404 });
  });
  assert.equal(missingPost.textContent, "Post not found (404)");

  let requestOptions;
  const created = await task8.createPost({ title: "Test", body: "Body", userId: 1 }, function (url, options) {
    assert.equal(url, task8.CREATE_POST_URL);
    requestOptions = options;
    return Promise.resolve({
      ok: true,
      status: 201,
      json: function () { return Promise.resolve({ id: 101, title: "Test", body: "Body", userId: 1 }); }
    });
  });
  assert.equal(requestOptions.method, "POST");
  assert.equal(requestOptions.headers["Content-Type"], "application/json");
  assert.equal(JSON.parse(requestOptions.body).userId, 1);
  assert.equal(created.status, 201);
  assert.equal(created.post.id, 101);

  const loading = new FakeElement("p");
  const asyncTarget = new FakeElement("div");
  const asyncPost = await task9.getPostAsync(50, function () {
    return Promise.resolve({ ok: true, json: function () { return Promise.resolve({ id: 50, title: "Async title", body: "Async body" }); } });
  }, { loadingElement: loading, resultElement: asyncTarget });
  assert.equal(asyncPost.id, 50);
  assert.equal(loading.textContent, "");
  assert.match(textContent(asyncTarget), /Async title/);
  const asyncMissing = new FakeElement("div");
  await task9.getPostAsync(999, function () {
    return Promise.resolve({ ok: false, status: 404 });
  }, { loadingElement: loading, resultElement: asyncMissing });
  assert.equal(asyncMissing.textContent, "Post not found (404)");
  assert.equal(loading.textContent, "");

  const sequenceTarget = new FakeElement("div");
  const oldConsoleLog = console.log;
  console.log = function () {};
  const sequenceTitles = await task9.loadPostsSequentially(function (url) {
    const id = Number(url.split("/").pop());
    return Promise.resolve({ ok: true, json: function () { return Promise.resolve({ id: id, title: "Title " + id }); } });
  }, sequenceTarget, loading);
  console.log = oldConsoleLog;
  assert.deepEqual(sequenceTitles, ["Title 1", "Title 2", "Title 3"]);
  assert.match(textContent(sequenceTarget), /Title 3/);
}

async function testTask10() {
  const dashboardTarget = new FakeElement("section");
  let activeRequests = 0;
  let maxActiveRequests = 0;
  const dataByPath = {
    "/users/1": { id: 1, name: "Asha", company: { name: "Northwind" } },
    "/posts?userId=1": [
      { id: 1, title: "Post one" },
      { id: 2, title: "Post two" },
      { id: 3, title: "Post three" },
      { id: 4, title: "Post four" }
    ],
    "/todos?userId=1": [
      { id: 1, completed: true },
      { id: 2, completed: false },
      { id: 3, completed: true }
    ]
  };
  const fetchMock = function (url) {
    activeRequests += 1;
    maxActiveRequests = Math.max(maxActiveRequests, activeRequests);
    const path = url.replace(task10.DASHBOARD_API, "");
    return new Promise(function (resolve) {
      setTimeout(function () {
        activeRequests -= 1;
        resolve({
          ok: true,
          json: function () { return Promise.resolve(dataByPath["/" + path]); }
        });
      }, 2);
    });
  };
  const data = await task10.loadDashboard(1, {
    fetchImpl: fetchMock,
    resultElement: dashboardTarget,
    compareTimings: false
  });
  assert.equal(data.user.name, "Asha");
  assert.equal(maxActiveRequests, 3);
  const dashboardText = textContent(dashboardTarget);
  assert.match(dashboardText, /Northwind/);
  assert.match(dashboardText, /Posts \(4\)/);
  assert.match(dashboardText, /Post three/);
  assert.doesNotMatch(dashboardText, /Post four/);
  assert.match(dashboardText, /2 of 3 completed/);

  let called = false;
  const invalidTarget = new FakeElement("section");
  assert.equal(await task10.loadDashboard(11, {
    fetchImpl: function () { called = true; },
    resultElement: invalidTarget
  }), null);
  assert.equal(called, false);
  assert.equal(invalidTarget.textContent, "Enter a user ID from 1 to 10.");
}

async function main() {
  await testTasks1To5();
  await testTasks6To9();
  await testTask10();
  console.log("All Assignment 2 unit checks passed.");
}

main().catch(function (error) {
  console.error(error);
  process.exitCode = 1;
});