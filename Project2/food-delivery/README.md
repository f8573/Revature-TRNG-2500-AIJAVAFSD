# TableTrail Food Delivery

A React and TypeScript single-page app using a local json-server mock API. Browse restaurants and dishes, filter menus, log in, manage a cart and place a simulated order.

## Run locally

Use Node.js 18 or later. From `frontend`, run `npm ci`.

1. Run `npm run mock` in one terminal. The mock API listens on http://localhost:3001.
2. Run `npm start` in another terminal. Open http://localhost:3000.
3. Log in with `demo@example.com` and `demo1234`.

The app saves the demo session and each user's cart in localStorage. Checkout is simulated in the browser. The mock credentials are for local exercises only.

To use another mock server address, set `REACT_APP_API_URL` in `frontend/.env.local` and restart the frontend.

## Checks

From `frontend`, run the following commands.

- `npm test -- --watchAll=false --runInBand` runs Jest and React Testing Library tests for pages, hooks, API calls and the cart flow.
- `npm run test:mock` runs HTTP tests against an isolated json-server instance on an available port.
- `npm run build` creates the production frontend build.

## Mock routes

| Route | Purpose |
| --- | --- |
| `GET /restaurants` | Restaurant catalog |
| `GET /restaurants/:id` | Restaurant details |
| `GET /dishes` | Dish catalog and filtering by `restaurantId` |
| `GET /dishes/:id` | Dish details |
| `POST /auth/login` | Validate demo credentials and return the demo user |

Catalog filters run in the frontend. The mock server uses `frontend/mock/db.json` as its seed data. The login route returns user details without the password.

## Project files

- `frontend/src` contains pages, routes, contexts, API services, hooks and tests.
- `frontend/mock` contains the seed data, mock server and HTTP tests.
- `AI_USAGE.md` records AI assistance and review.
