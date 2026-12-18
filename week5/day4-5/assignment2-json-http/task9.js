/* Task 9: Rewrite post loading with async/await. */
const ASYNC_POSTS_URL = "https://jsonplaceholder.typicode.com/posts/";

function createPostElements(post, resultElement) {
  resultElement.replaceChildren();
  const title = document.createElement("h2");
  title.textContent = post.title;
  const body = document.createElement("p");
  body.textContent = post.body;
  resultElement.append(title, body);
}

async function getPostAsync(id, fetchImpl, elements) {
  const fetcher = fetchImpl || fetch;
  const ui = elements || {};
  const loadingElement = ui.loadingElement || null;
  const resultElement = ui.resultElement || null;

  if (loadingElement) {
    loadingElement.textContent = "Loading...";
  }
  try {
    const response = await fetcher(ASYNC_POSTS_URL + encodeURIComponent(id));
    if (!response.ok) {
      const error = new Error("HTTP " + response.status);
      error.status = response.status;
      throw error;
    }
    const post = await response.json();
    if (resultElement) {
      createPostElements(post, resultElement);
    }
    return post;
  } catch (error) {
    if (resultElement) {
      resultElement.textContent = error.status === 404
        ? "Post not found (404)"
        : "Unable to load post: " + error.message;
    }
    return null;
  } finally {
    if (loadingElement) {
      loadingElement.textContent = "";
    }
  }
}

async function loadPostsSequentially(fetchImpl, outputElement, loadingElement) {
  const fetcher = fetchImpl || fetch;
  const target = outputElement || document.getElementById("sequenceResult");
  const loading = loadingElement || document.getElementById("loading");
  const ids = [1, 2, 3];
  const titles = [];
  target.replaceChildren();

  for (const id of ids) {
    const post = await getPostAsync(id, fetcher, { loadingElement: loading });
    if (post) {
      titles.push(post.title);
      const line = document.createElement("p");
      line.textContent = "Post " + id + ": " + post.title;
      target.append(line);
      console.log("Post " + id + " title:", post.title);
    } else {
      const line = document.createElement("p");
      line.textContent = "Could not load post " + id + ".";
      target.append(line);
    }
  }
  return titles;
}

if (typeof document !== "undefined") {
  const loading = document.getElementById("loading");
  document.getElementById("loadPost").addEventListener("click", function () {
    const id = document.getElementById("postId").value;
    getPostAsync(id, fetch, {
      loadingElement: loading,
      resultElement: document.getElementById("postResult")
    });
  });
  document.getElementById("loadFirstThree").addEventListener("click", function () {
    loadPostsSequentially(fetch, document.getElementById("sequenceResult"), loading);
  });
}
if (typeof module !== "undefined") {
  module.exports = {
    ASYNC_POSTS_URL: ASYNC_POSTS_URL,
    getPostAsync: getPostAsync,
    loadPostsSequentially: loadPostsSequentially
  };
}