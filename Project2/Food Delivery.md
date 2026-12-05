# Project Instructions

## Project Overview

You will build a React single-page application for a Food Delivery
System that consumes data from a REST API.

The theme of your application is Food Delivery. The application is built
around two entities:

- Restaurants
- Dishes

Your application should consume a mock REST API (json-server) that
exposes these two entities.

Users should be able to browse, search, filter, and view restaurants and
dishes retrieved from the REST API through a responsive and
easy-to-use interface.

The application must also include a simple authentication system that
allows users to log in and log out. Authentication and the cart may be
simulated using browser storage or application state and do not require
a backend server.

Your application should demonstrate modern React development practices
while providing a polished user experience.

This project will be completed in small groups (3-4 developers). Team 
members should collaborate on the application's design, architecture, and
implementation while dividing responsibilities across the project. Each
associate should contribute meaningful functionality to the application
and participate in planning, development, testing, and documentation.

## Team Assignments - TBA


Before getting started on the project, let your trainer know your project theme. All project
**themes will be first-come-first-served**, and no two teams should be doing the same project theme.

## Tools and Technologies Used

### Required Technologies

- React
- Create React App (to create, serve, build, and test the application)
- TypeScript
- HTML5
- CSS3 (or SCSS)
- React Router
- Fetch API (or Axios)
- React Hook Form (or controlled form components)
- json-server (mock REST API)
- Jest + React Testing Library
- Node.js + npm
- Git
- GitHub

### Required Concepts

- Functional Components
- Component Composition
- Props and Callback Props (component communication)
- State and Derived State (`useState`, `useMemo`)
- Custom Hooks and Context API
- Conditional Rendering and List Rendering (`&&`, ternary, `map()` with `key`)
- JSX Expressions and Event Handling
- Formatting Utilities (currency, date, text)
- Client-side Routing
- Protected Routes
- Forms
- Form Validation
- REST API Consumption
- Asynchronous Programming (Promises, `async`/`await`, `useEffect`)
- Local Storage or Session Storage
- Responsive Design

## REST API

Base URL: `http://localhost:3001`

### Entities

- **Restaurant** – `id`, `name`, `cuisine`, `rating`, `deliveryTime`, `image`
- **Dish** – `id`, `restaurantId`, `name`, `category`, `price`, `veg`, `description`, `image`

### Endpoints

| Entity | Method | Endpoint | Purpose |
| --- | --- | --- | --- |
| Restaurant | GET | `/restaurants` | List all restaurants |
| Restaurant | GET | `/restaurants?q={text}` | Search restaurants |
| Restaurant | GET | `/restaurants?cuisine={cuisine}&rating_gte={n}` | Filter restaurants |
| Restaurant | GET | `/restaurants/{id}` | Restaurant details |
| Restaurant | GET | `/restaurants/{id}/dishes` | Restaurant menu |
| Dish | GET | `/dishes` | List all dishes |
| Dish | GET | `/dishes?name_like={text}` | Search dishes |
| Dish | GET | `/dishes?category={category}&veg=true&price_gte={min}&price_lte={max}` | Filter dishes |
| Dish | GET | `/dishes?_sort=price&_order=asc` | Sort dishes |
| Dish | GET | `/dishes/{id}` | Dish details |
| Dish | GET | `/dishes/{id}?_expand=restaurant` | Dish details with its restaurant |

## Suggested Architecture

### Components

Responsibilities include:
- Creating reusable functional UI components
- Displaying restaurants, dishes, and cart data
- Managing user interaction
- Communicating with parent and child components through props and callback props
- Keeping components modular and maintainable

### Services

Responsibilities include:
- Making REST API requests with Fetch (or Axios)
- Managing communication with the restaurants and dishes endpoints
- Organizing reusable API logic
- Handling and translating request errors
- Being shared across components through custom hooks or context

### Routing

Responsibilities include:
- Managing navigation between pages
- Protecting authenticated routes (such as cart and checkout) with protected routes
- Supporting login and logout navigation
- Handling unknown routes (e.g., a "not found" page)

### State Management

Responsibilities include:
- Managing authentication state in a shared context
- Managing API data (restaurants and dishes)
- Managing cart state in browser storage
- Tracking loading and error states
- Sharing data between components where appropriate, using Context API, `useState`, and/or `useReducer`

## Instructions

1. **Set Up the Project**\
   Create a React application using Create React App, initialize a Git
   repository, and commit changes regularly throughout development.

2. **Plan the Application**\
   Work with your team to confirm the Food Delivery theme, set up the
   json-server REST API with the Restaurant and Dish entities, and
   divide project responsibilities.

3. **Create the User Interface**\
   Build reusable functional components and multiple pages (such as
   home, restaurants, restaurant menu, dish details, cart, and
   checkout) connected through React Router.

4. **Consume the REST API**\
   Use service modules and Fetch (or Axios) to retrieve, display,
   search, and filter restaurants and dishes from the REST API while
   handling loading and error states.

5. **Implement Authentication**\
   Create a simple login/logout experience using browser storage or
   application state, managed by an authentication context, and protect
   appropriate routes (such as cart and checkout) with protected
   routes.

6. **Manage Application State**\
   Use hooks, custom hooks, and the Context API (with `useReducer` where
   appropriate) to organize state, manage the cart, and share data
   between components.

7. **Validate User Input**\
   Use React Hook Form (or controlled components) with built-in and/or
   custom validation rules (such as login and checkout forms), and
   display meaningful feedback for invalid data and application errors.

8. **Test the Application**\
   Write unit tests using Jest and React Testing Library to verify
   components, services, protected routes, authentication, and API
   communication (using mocked HTTP responses), and verify navigation
   and user interactions.

9. **Document the Project**\
   Create a README describing the application's purpose, technologies,
   architecture, REST API endpoints, setup instructions, features, and
   known limitations.

## User Stories

### Authentication

- US-01: As a user, I want to log into the application so that I can
  access my cart and checkout.
- US-02: As a user, I want to log out so that my session ends
  securely.
- US-03: As a user, I want my login state to persist while I continue
  browsing and ordering food.

### Navigation

- US-04: As a user, I want to navigate between restaurants, menus, and
  cart without refreshing the browser.
- US-05: As a user, I want cart and checkout pages to require
  authentication before they can be viewed.

### REST API

- US-06: As a user, I want to view restaurants and dishes retrieved
  from the REST API.
- US-07: As a user, I want the application to indicate when
  restaurants and dishes are loading.
- US-08: As a user, I want to receive meaningful feedback if the API
  cannot be reached.

### Search and Filtering

- US-09: As a user, I want to search for restaurants and dishes.
- US-10: As a user, I want to filter restaurants by cuisine or rating
  and dishes by category, price, or veg/non-veg.
- US-11: As a user, I want to view detailed information about an
  individual restaurant or dish.

### User Experience

- US-12: As a user, I want the application to display restaurants and
  dishes in a clean and organized layout.
- US-13: As a user, I want login and checkout forms to validate my
  input before submission.
- US-14: As a user, I want the application to work across different
  screen sizes.
- US-15: As a user, I want meaningful error messages whenever
  something goes wrong.

## Project Requirements Checklist

- Project is built as a React application using Create React App, modern React
  development practices, and a clean project structure.
- Application uses reusable functional components, custom hooks, the
  Context API, and client-side routing to organize functionality.
- Application integrates with the json-server REST API (Restaurant and
  Dish entities) through Fetch (or Axios) and appropriately handles
  loading, success, and error states.
- Application implements a functional login/logout experience with
  protected routes and persistent authentication state.
- Application provides intuitive navigation, responsive layouts, and a
  polished user experience.
- Application uses React Hook Form (or controlled components) to
  validate user input and provides clear feedback for invalid input and
  application errors.
- Application demonstrates clean, maintainable, and well-documented
  code following TypeScript and React best practices.
- Application includes unit tests for key components, hooks, services,
  and protected routes, along with validation of key application
  functionality.
- Project includes a complete README with setup instructions,
  application architecture, REST API documentation, and execution steps.
- Project is maintained in a shared Git repository with meaningful
  commit history demonstrating consistent contributions from all team
  members.
