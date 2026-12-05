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

**AI Assistant usage is a mandatory project requirement.** Every
participant must use an AI assistant to generate React components, state
management, and API integration, and must apply the generated code in
the project. All
AI-generated code must be reviewed, understood, tested, and refined by
the team before it is committed.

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
- AI coding assistant (e.g., GitHub Copilot, ChatGPT, or Claude)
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
- AI-Assisted React Component Generation
- AI-Assisted State Management
- AI-Assisted API Integration

### AI Assistant Usage Requirements (Mandatory)

Every participant must:
- Use an AI assistant to generate the React components for the feature
  they own (e.g., `RestaurantCard`, `DishCard`, `SearchBar`,
  `FilterPanel`, `CartItem`, `LoginForm`)
- Use an AI assistant to generate the state management for the feature
  they own (e.g., `AuthContext`, `CartContext` with `useReducer`,
  custom hooks such as `useRestaurants`, `useDishes`, `useCart`)
- Use an AI assistant to generate the API integration for the feature
  they own (e.g., service functions for the Restaurant and Dish
  endpoints, request and response types, error handling, and
  data-fetching hooks such as `useRestaurants` and `useDishes`)
- Apply the AI-generated components, state, and API integration in the
  project, so they are integrated, working, and used in the running
  application
- Review, understand, and refine all AI-generated code, and be able to
  explain it during evaluation
- Write unit tests for the AI-generated components, state, and API
  integration (using mocked HTTP responses)
- Record each AI usage in an `AI_USAGE.md` file (participant, AI tool,
  prompt, what was generated, changes made, file path)

## Suggested Architecture

### Components

Responsibilities include:
- Creating reusable functional UI components
- Generating components with an AI assistant (mandatory) and refining them to team standards
- Displaying restaurants, dishes, and cart data
- Managing user interaction
- Communicating with parent and child components through props and callback props
- Keeping components modular and maintainable

### Services

Responsibilities include:
- Generating API service functions, types, and error handling with an AI assistant (mandatory)
- Making REST API requests with Fetch (or Axios)
- Managing communication with the REST API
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
- Generating state logic (context, reducers, custom hooks) with an AI assistant (mandatory)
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
   Each participant must use an AI assistant to generate reusable
   functional components and pages (such as home, restaurants,
   restaurant menu, dish details, cart, and checkout), review and refine
   them, and apply them in the project through React Router.

4. **Consume the REST API**\
   Each participant must use an AI assistant to generate service
   modules and data-fetching hooks with Fetch (or Axios) to retrieve,
   display, search, and filter restaurants and dishes from the REST API
   while handling loading and error states. Review the generated
   integration and apply it in the project.

5. **Implement Authentication**\
   Create a simple login/logout experience using browser storage or
   application state, managed by an authentication context, and protect
   appropriate routes (such as cart and checkout) with protected
   routes.

6. **Manage Application State**\
   Each participant must use an AI assistant to generate state
   management with hooks, custom hooks, and the Context API (with
   `useReducer` where appropriate) to organize state, manage the cart,
   and share data between components, and apply it in the project.
   Review and test the generated logic.

7. **Validate User Input**\
   Use React Hook Form (or controlled components) with built-in and/or
   custom validation rules (such as login and checkout forms), and
   display meaningful feedback for invalid data and application errors.

8. **Test the Application**\
   Write unit tests using Jest and React Testing Library to verify
   components (including AI-generated components, state, and API
   integration), services, protected routes, authentication, and API
   communication (using mocked HTTP responses), and verify navigation
   and user interactions.

9. **Document the Project**\
   Create a README describing the application's purpose, technologies,
   architecture, AI assistant usage (with `AI_USAGE.md`), REST API,
   setup instructions, features, and known limitations.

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

- Project is built as a React application using Create React App,
  modern React development practices, and a clean project structure.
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
- Every participant uses an AI assistant to generate React components
  for their feature and applies them in the project.
- Every participant uses an AI assistant to generate state management
  (context, reducers, custom hooks) and applies it in the project.
- Every participant uses an AI assistant to generate API integration
  (service functions, types, error handling, data-fetching hooks) and
  applies it in the project.
- All AI-generated code is reviewed, tested, and recorded in
  `AI_USAGE.md`.
- Project is maintained in a shared Git repository with meaningful
  commit history demonstrating consistent contributions from all team
  members.
