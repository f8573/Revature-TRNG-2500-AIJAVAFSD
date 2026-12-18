/* Task 6: Fetch users and render cards without innerHTML. */
const USERS_URL = "https://jsonplaceholder.typicode.com/users";

function fetchUsers(fetchImpl) {
  const fetcher = fetchImpl || fetch;
  return fetcher(USERS_URL).then(function (response) {
    if (!response.ok) {
      throw new Error("HTTP " + response.status);
    }
    return response.json();
  });
}

function renderUsers(users, resultElement) {
  resultElement.replaceChildren();
  users.forEach(function (user) {
    const card = document.createElement("article");
    card.className = "user-card";

    const name = document.createElement("h2");
    name.textContent = user.name;

    const email = document.createElement("p");
    email.textContent = "Email: " + user.email;

    const city = document.createElement("p");
    city.textContent = "City: " + user.address.city;

    card.append(name, email, city);
    resultElement.append(card);
  });
}

function loadUsers(fetchImpl, resultElement) {
  const fetcher = fetchImpl || fetch;
  const target = resultElement || document.getElementById("result");
  target.textContent = "Loading...";

  return fetcher(USERS_URL)
    .then(function (response) {
      if (!response.ok) {
        throw new Error("HTTP " + response.status);
      }
      return response.json();
    })
    .then(function (users) {
      renderUsers(users, target);
      return users;
    })
    .catch(function (error) {
      target.textContent = "Unable to load users: " + error.message;
      return [];
    });
}

if (typeof document !== "undefined") {
  document.getElementById("loadUsers").addEventListener("click", function () {
    loadUsers();
  });
}
if (typeof module !== "undefined") {
  module.exports = { USERS_URL: USERS_URL, fetchUsers: fetchUsers, renderUsers: renderUsers, loadUsers: loadUsers };
}