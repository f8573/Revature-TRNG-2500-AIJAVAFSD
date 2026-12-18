/* Task 8: Send a JSON POST request and print the created post. */
const CREATE_POST_URL = "https://jsonplaceholder.typicode.com/posts";

function createPost(post, fetchImpl) {
  const fetcher = fetchImpl || fetch;
  return fetcher(CREATE_POST_URL, {
    method: "POST",
    headers: { "Content-Type": "application/json" },
    body: JSON.stringify(post)
  }).then(function (response) {
    if (!response.ok) {
      throw new Error("HTTP " + response.status);
    }
    return response.json().then(function (createdPost) {
      return { post: createdPost, status: response.status };
    });
  });
}

function runCreatePost(fetchImpl, logger) {
  const output = logger || console;
  const newPost = {
    title: "JavaScript fetch practice",
    body: "A JSONPlaceholder POST request example.",
    userId: 1
  };

  return createPost(newPost, fetchImpl)
    .then(function (result) {
      output.log("Server response:", result.post);
      output.log("Assigned ID:", result.post.id);
      output.log("HTTP status:", result.status);
      // HTTP 201 Created means the server accepted and created the resource.
      return result;
    })
    .catch(function (error) {
      output.error("Unable to create post:", error.message);
      return null;
    });
}

if (typeof module === "undefined" || (typeof require !== "undefined" && require.main === module)) {
  runCreatePost();
}
if (typeof module !== "undefined") {
  module.exports = { CREATE_POST_URL: CREATE_POST_URL, createPost: createPost, runCreatePost: runCreatePost };
}