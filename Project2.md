# Project Instructions

## Project Overview

You will build a React single-page application for a Food Delivery
System that consumes data from a public REST API.

The theme of your application is Food Delivery. Examples of what the
application can include:

- Restaurants
- Menus
- Dishes
- Cuisines
- Categories
- Cart
- Orders
- Order tracking

Your application's theme should be built around a publicly available food API.

Users should be able to browse, search, filter, and view restaurants and
dishes retrieved from the external API through a responsive and
easy-to-use interface.

The application must also include a simple authentication system that
allows users to log in and log out. Authentication may be simulated
using browser storage or application state and does not require a
backend server.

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
- API Consumption
- Asynchronous Programming (Promises, `async`/`await`, `useEffect`)
- Local Storage or Session Storage
- Responsive Design

## Suggested Architecture

### Components

Responsibilities include:
- Creating reusable functional UI components
- Displaying restaurants, dishes, cart, and order data
- Managing user interaction
- Communicating with parent and child components through props and callback props
- Keeping components modular and maintainable

### Services

Responsibilities include:
- Making API requests with Fetch (or Axios)
- Managing communication with external food APIs
- Organizing reusable API logic
- Handling and translating request errors
- Being shared across components through custom hooks or context

### Routing

Responsibilities include:
- Managing navigation between pages
- Protecting authenticated routes (such as checkout and orders) with protected routes
- Supporting login and logout navigation
- Handling unknown routes (e.g., a "not found" page)

### State Management

Responsibilities include:
- Managing authentication state in a shared context
- Managing API data (restaurants and dishes)
- Managing cart and order state
- Tracking loading and error states
- Sharing data between components where appropriate, using Context API, `useState`, and/or `useReducer`

## Instructions

1. **Set Up the Project**\
   Create a React application using Create React App, initialize a Git
   repository, and commit changes regularly throughout development.

2. **Plan the Application**\
   Work with your team to confirm the Food Delivery theme, select an
   external food REST API, and divide project responsibilities.

3. **Create the User Interface**\
   Build reusable functional components and multiple pages (such as
   home, menu, dish details, cart, checkout, and orders) connected
   through React Router.

4. **Consume an External API**\
   Use service modules and Fetch (or Axios) to retrieve, display,
   search, and filter restaurants and dishes from a public REST API
   while handling loading and error states.

5. **Implement Authentication**\
   Create a simple login/logout experience using browser storage or
   application state, managed by an authentication context, and protect
   appropriate routes (such as checkout and orders) with protected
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
   architecture, API, setup instructions, features, and known
   limitations.

## User Stories

### Authentication

- US-01: As a user, I want to log into the application so that I can
  place orders and view my order history.
- US-02: As a user, I want to log out so that my session ends
  securely.
- US-03: As a user, I want my login state to persist while I continue
  browsing and ordering food.

### Navigation

- US-04: As a user, I want to navigate between restaurants, menus, cart,
  and orders without refreshing the browser.
- US-05: As a user, I want checkout and order pages to require
  authentication before they can be viewed.

### External API

- US-06: As a user, I want to view restaurants and dishes retrieved
  from an external API.
- US-07: As a user, I want the application to indicate when the menu
  is loading.
- US-08: As a user, I want to receive meaningful feedback if the menu
  cannot be loaded.

### Search and Filtering

- US-09: As a user, I want to search for dishes and restaurants.
- US-10: As a user, I want to filter dishes by category or cuisine.
- US-11: As a user, I want to view detailed information about an
  individual dish.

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
- Application integrates with at least one external food REST API
  through Fetch (or Axios) and appropriately handles loading, success,
  and error states.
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
  application architecture, API documentation, and execution steps.
- Project is maintained in a shared Git repository with meaningful
  commit history demonstrating consistent contributions from all team
  members.
