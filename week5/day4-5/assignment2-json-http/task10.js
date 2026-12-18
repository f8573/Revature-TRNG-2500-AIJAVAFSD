/* Task 10: Load a user dashboard with parallel requests and compare timings. */
const DASHBOARD_API = "https://jsonplaceholder.typicode.com/";

function fetchJSON(url, fetchImpl) {
  const fetcher = fetchImpl || fetch;
  return fetcher(url).then(function (response) {
    if (!response.ok) {
      throw new Error("HTTP " + response.status + " for " + url);
    }
    return response.json();
  });
}

function renderDashboard(data, resultElement) {
  const completedCount = data.todos.filter(function (todo) {
    return todo.completed;
  }).length;

  resultElement.replaceChildren();
  const heading = document.createElement("h2");
  heading.textContent = data.user.name;
  const company = document.createElement("p");
  company.textContent = "Company: " + data.user.company.name;
  const postHeading = document.createElement("h3");
  postHeading.textContent = "Posts (" + data.posts.length + ")";
  const postList = document.createElement("ul");
  data.posts.slice(0, 3).forEach(function (post) {
    const item = document.createElement("li");
    item.textContent = post.title;
    postList.append(item);
  });
  const todos = document.createElement("p");
  todos.textContent = completedCount + " of " + data.todos.length + " completed";

  resultElement.append(heading, company, postHeading, postList, todos);
  return { completed: completedCount, total: data.todos.length };
}

async function loadDashboard(userId, options) {
  const settings = options || {};
  const fetcher = settings.fetchImpl || fetch;
  const resultElement = settings.resultElement || document.getElementById("result");
  const shouldCompare = settings.compareTimings !== false;
  const id = Number(userId);

  if (!Number.isInteger(id) || id < 1 || id > 10) {
    resultElement.textContent = "Enter a user ID from 1 to 10.";
    return null;
  }

  resultElement.textContent = "Loading dashboard...";
  const urls = [
    DASHBOARD_API + "users/" + id,
    DASHBOARD_API + "posts?userId=" + id,
    DASHBOARD_API + "todos?userId=" + id
  ];

  try {
    if (shouldCompare) {
      console.time("Parallel requests with Promise.all");
    }
    const values = await Promise.all(urls.map(function (url) {
      return fetchJSON(url, fetcher);
    }));
    if (shouldCompare) {
      console.timeEnd("Parallel requests with Promise.all");
      console.time("Three sequential requests");
      // This second pass measures the same endpoints one after another.
      for (const url of urls) {
        await fetchJSON(url, fetcher);
      }
      console.timeEnd("Three sequential requests");
      // In one live run, Promise.all took about 130 ms and sequential requests about 187 ms. Network timing varies, but Promise.all overlaps the requests.
    }

    const data = { user: values[0], posts: values[1], todos: values[2] };
    renderDashboard(data, resultElement);
    return data;
  } catch (error) {
    resultElement.textContent = "Unable to load dashboard: " + error.message;
    return null;
  }
}

if (typeof document !== "undefined") {
  document.getElementById("showDashboard").addEventListener("click", function () {
    const id = document.getElementById("userId").value;
    loadDashboard(id);
  });
}
if (typeof module !== "undefined") {
  module.exports = {
    DASHBOARD_API: DASHBOARD_API,
    fetchJSON: fetchJSON,
    renderDashboard: renderDashboard,
    loadDashboard: loadDashboard
  };
}
