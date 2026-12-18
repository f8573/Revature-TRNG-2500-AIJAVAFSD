const assert = require("node:assert/strict");

class FakeElement {
  constructor() {
    this.children = [];
    this.textContent = "";
  }
  append(...elements) {
    this.children.push(...elements);
  }
  replaceChildren(...elements) {
    this.children = [];
    this.textContent = "";
    this.append(...elements);
  }
}

global.document = { createElement: function () { return new FakeElement(); } };

global.document = undefined;
const { fetchUsers } = require("./task6.js");
const { getPost } = require("./task7.js");
const { createPost } = require("./task8.js");
const { getPostAsync, loadPostsSequentially } = require("./task9.js");
const { loadDashboard } = require("./task10.js");
global.document = { createElement: function () { return new FakeElement(); } };

async function main() {
  const users = await fetchUsers();
  assert.ok(users.length >= 1);
  console.log("GET users: passed (" + users.length + " users)");

  const post1 = await getPost(1);
  const post50 = await getPost(50);
  assert.ok(post1.title);
  assert.ok(post50.title);
  await assert.rejects(getPost(999), function (error) {
    return error.status === 404;
  });
  console.log("GET posts 1 and 50 plus 404 for 999: passed");

  const created = await createPost({
    title: "Live API smoke check",
    body: "Assignment 2 POST verification.",
    userId: 1
  });
  assert.equal(created.status, 201);
  assert.ok(created.post.id);
  console.log("POST new post: passed with status " + created.status + " and id " + created.post.id);

  const loading = new FakeElement();
  const asyncMissing = new FakeElement();
  assert.equal(await getPostAsync(999, fetch, { loadingElement: loading, resultElement: asyncMissing }), null);
  assert.equal(asyncMissing.textContent, "Post not found (404)");
  assert.equal(loading.textContent, "");
  console.log("Async GET 999: passed with the required not-found message");

  const sequenceOutput = new FakeElement();
  const titles = await loadPostsSequentially(fetch, sequenceOutput, loading);
  assert.equal(titles.length, 3);
  assert.equal(loading.textContent, "");
  console.log("Sequential GET posts 1, 2, and 3: passed");

  const dashboard = new FakeElement();
  const data = await loadDashboard(1, {
    resultElement: dashboard,
    compareTimings: true
  });
  assert.ok(data);
  assert.ok(data.user.company.name);
  assert.ok(data.posts.length > 0);
  assert.ok(Array.isArray(data.todos));
  console.log("Dashboard API and timing comparison: passed");
}

main().catch(function (error) {
  console.error(error);
  process.exitCode = 1;
});