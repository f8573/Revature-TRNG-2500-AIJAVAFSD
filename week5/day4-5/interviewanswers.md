# JavaScript Interview Answers

## JavaScript fundamentals

1. **What is JavaScript?** A dynamically typed programming language used for browser interactions, servers, and other runtimes; it supports event-driven and asynchronous programming.
2. **What data types does it have?** Primitives are string, number, bigint, boolean, undefined, null, and symbol; objects include arrays, functions, and plain objects.
3. **Primitive vs non-primitive values?** Primitives are immutable values assigned or passed by value; objects are mutable reference values, though JavaScript passes the reference value itself.
4. **What is type coercion?** It is conversion between types; implicit coercion happens in operations, while explicit conversion uses functions such as `Number(value)` or `String(value)`.
5. **`==` vs `===`?** `==` permits type coercion before comparison; `===` compares type and value without coercion.
6. **`var`, `let`, and `const`?** `var` is function-scoped and can be redeclared; `let` and `const` are block-scoped, and `const` cannot be reassigned.
7. **What are JavaScript scopes?** Global scope is broadly accessible, function scope is limited to a function, and block scope is limited to `{}` blocks for `let` and `const`.
8. **What is hoisting?** JavaScript processes declarations before executing their scope; `var` is initialized to `undefined`, while `let`/`const` remain uninitialized until their declaration.
9. **What is the Temporal Dead Zone?** The period from entering a block until a `let` or `const` declaration is evaluated; accessing it during that period throws `ReferenceError`.
10. **`null` vs `undefined`?** `null` is an intentional empty value; `undefined` usually means a value was not assigned or is missing.
11. **What are arrays and common methods?** Arrays are ordered, indexed collections; common methods include `push`, `pop`, `slice`, `splice`, `map`, `filter`, and `reduce`.
12. **`map`, `filter`, and `reduce`?** `map` transforms every item, `filter` keeps matching items, and `reduce` combines items into one accumulated result.
13. **Function declaration vs expression?** A declaration names a function and is available throughout its scope; an expression creates a function value assigned or passed elsewhere.
14. **Arrow functions?** They provide concise syntax and capture `this` lexically; they do not have their own `arguments` and cannot be called with `new`.
15. **Template literals?** Backtick strings support interpolation with `${expression}` and can span multiple lines.
16. **Default parameters?** They provide a value when an argument is omitted or is `undefined`; an explicit `null` does not trigger the default.
17. **Spread and rest?** `...` spreads iterable/object contents into a new context, while rest gathers remaining arguments or properties into one array/object.
18. **Strict mode?** It enables stricter parsing and runtime rules, including errors for some silent mistakes such as assigning to an undeclared variable.
19. **What is `this`?** In regular functions its value depends on how the function is called; arrow functions capture `this` from their surrounding scope.
20. **JavaScript classes?** Classes are syntax over the prototype system; they define constructors and methods and can inherit with `extends` and `super`.
21. **How does error handling work?** `try` runs risky code, `catch` handles a thrown error, and `finally` runs cleanup whether the operation succeeds or fails.

## DOM

22. **What is the DOM?** The Document Object Model is the browser's object representation of an HTML document, which JavaScript can inspect and change.
23. **What is the DOM tree?** It is a parent-child tree rooted at `document`, typically with `html`, `head` and `body` elements and nested elements or text nodes.
24. **`getElementById` vs `querySelector`?** `getElementById` finds an element by its ID; `querySelector` accepts any CSS selector and returns the first match.
25. **`querySelector` vs `querySelectorAll`?** The first returns one matching element or `null`; the second returns a static `NodeList` of all matches.
26. **How do you change element content?** Set `textContent` for plain text, or create and append DOM nodes; use `innerHTML` only for trusted markup.
27. **`innerHTML`, `innerText`, and `textContent`?** `innerHTML` parses markup, `innerText` reflects rendered text, and `textContent` reads or writes text without HTML parsing.
28. **Create, append, and remove elements?** Use `document.createElement`, set safe properties or `textContent`, call `append`/`appendChild`, and remove with `element.remove()`.
29. **Change CSS or classes?** Use `element.style` for direct inline styles and `element.classList.add`, `remove`, or `toggle` for classes.
30. **What is DOM traversal?** It is moving among related nodes, such as `parentElement`, `children`, `nextElementSibling`, and `previousElementSibling`.
31. **What are events and event listeners?** Events represent user or browser actions; listeners run code in response, added with `addEventListener`.
32. **`addEventListener` vs inline handlers?** `addEventListener` separates behavior from HTML and supports multiple listeners and options; inline handlers mix code into markup.
33. **What is event bubbling?** After an event occurs on a target, it propagates upward through ancestor elements.
34. **What is event capturing?** It is the earlier propagation phase from ancestors down toward the target; listeners opt in with the capture option.
35. **What is event delegation?** An ancestor handles events from its descendants, often by checking `event.target` or `closest`; this works well for dynamic lists.
36. **`target` vs `currentTarget`?** `target` is the element where the event originated; `currentTarget` is the element whose listener is running.
37. **`preventDefault` vs `stopPropagation`?** `preventDefault` cancels the browser's default action; `stopPropagation` stops the event from moving through the DOM.

## HTTP and asynchronous programming

38. **What is JSON?** A text format for exchanging structured data using objects, arrays, strings, numbers, booleans, and null.
39. **`JSON.stringify` vs `JSON.parse`?** `stringify` converts a JavaScript value to JSON text; `parse` converts JSON text to a JavaScript value.
40. **Synchronous vs asynchronous programming?** Synchronous work blocks the current flow until it finishes; asynchronous work lets the program continue and reports completion later.
41. **What is a callback?** A function passed to another function to run later, often when an asynchronous operation completes.
42. **What is a Promise?** An object representing the eventual success or failure of an asynchronous operation.
43. **Promise states?** A promise is pending, fulfilled with a value, or rejected with a reason.
44. **`.then`, `.catch`, and `.finally`?** `then` handles fulfillment, `catch` handles rejection, and `finally` runs after either outcome for cleanup.
45. **What is Promise chaining?** Each `then` returns a promise so later steps can use earlier results; thrown errors or rejected promises propagate to a `catch`.
46. **What is Fetch and how do you GET?** `fetch(url)` returns a Promise for a `Response`; check `response.ok`, then parse with `response.json()`.
47. **How do you send POST, PUT, and DELETE?** Pass `method`, headers, and (for JSON writes) `body: JSON.stringify(data)` in the options; check the response status.
48. **Fetch vs XMLHttpRequest?** Fetch is a Promise-based API with a modern interface; XMLHttpRequest is an older event-based API with built-in upload/download progress events.
49. **`async` and `await`?** An `async` function always returns a Promise; `await` pauses that function until a Promise settles and can be paired with `try`/`catch`.
50. **`.then()` vs `async`/`await`?** Both use Promises; `.then()` chains callbacks, while `async`/`await` expresses the same flow in sequential-looking code with `try`/`catch` for errors.
