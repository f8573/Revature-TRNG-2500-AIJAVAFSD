/* Task 7: Fetch a post and report HTTP failures explicitly.
   fetch() resolves for HTTP 404 responses; it rejects only for network-level
   failures, so check response.ok before parsing the body. */
const POSTS_URL = "https://jsonplaceholder.typicode.com/posts/";

function getPost(id, fetchImpl) {
  const fetcher = fetchImpl || fetch;
  return fetcher(POSTS_URL + encodeURIComponent(id)).then(function (response) {
    if (!response.ok) {
      const error = new Error("HTTP " + response.status);
      error.status = response.status;
      throw error;
    }
    return response.json();
  });
}

function showPost(id, resultElement, fetchImpl) {
  const target = resultElement || document.getElementById("result");
  target.textContent = "Loading...";

  return getPost(id, fetchImpl)
    .then(function (post) {
      target.replaceChildren();
      const title = document.createElement("h2");
      title.textContent = post.title;
      const body = document.createElement("p");
      body.textContent = post.body;
      target.append(title, body);
      return post;
    })
    .catch(function (error) {
      target.textContent = error.status === 404
        ? "Post not found (404)"
        : "Unable to load post: " + error.message;
      return null;
    });
}

if (typeof document !== "undefined") {
  document.getElementById("loadPost").addEventListener("click", function () {
    const id = document.getElementById("postId").value;
    showPost(id);
  });
}
if (typeof module !== "undefined") {
  module.exports = { POSTS_URL: POSTS_URL, getPost: getPost, showPost: showPost };
}