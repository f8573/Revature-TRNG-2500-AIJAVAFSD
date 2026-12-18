# Week 5 Day 4–5 Assignment 2 Solutions

The ten JavaScript solutions and four requested HTML pages are in this folder. Each task includes comments and prints or renders its result.

## Run the scripts

Run the console examples for Tasks 1–5 and Task 8 with Node.js:

    node task1.js
    node task2.js
    node task3.js
    node task4.js
    node task5.js
    node task8.js

Open task6.html, task7.html, task9.html, or task10.html to use the browser tasks. If the browser blocks requests from a file URL, start a local server from this folder with python -m http.server 8000, then open the matching page at http://localhost:8000/.

Task 7 can be checked with post IDs 1 and 50 for success, and 999 for the 404 message. Task 9 includes a button that loads posts 1, 2, and 3 in order. Task 10 accepts user IDs 1 through 10 and logs Promise.all and sequential request timings in the browser console.

## Automated checks

Run:

    node test_assignment2.js

The test suite checks JSON serialization, validation, order totals, Promise results, HTTP status handling, safe DOM rendering, the loading state, and parallel dashboard requests. It uses mocked responses, so it does not require network access.
For live network checks, run:

    node test_live_api.js

This smoke test calls JSONPlaceholder and needs internet access. The offline suite remains independent of the API.