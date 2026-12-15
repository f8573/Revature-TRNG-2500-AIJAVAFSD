import React from "react";
import { render, screen, waitFor } from "@testing-library/react";
import userEvent from "@testing-library/user-event";
import App from "./App";
import { api } from "./api";

jest.mock("./api", () => {
  const actual = jest.requireActual("./api");
  return { ...actual, api: {
    restaurants: jest.fn(), restaurant: jest.fn(), restaurantDishes: jest.fn(),
    dishes: jest.fn(), dish: jest.fn(), login: jest.fn()
  } };
});
const restaurant = { id: 1, name: "Spice Garden", cuisine: "Indian", rating: 4.8, description: "Fresh food" };
const dish = { id: 1, restaurantId: 1, name: "Paneer Tikka", category: "Starter", price: 12.5, vegetarian: true, description: "Grilled paneer" };
const session = { user: { id: 1, name: "Demo Diner", email: "demo@example.com" } };

beforeEach(() => {
  localStorage.clear();
  window.history.replaceState({}, "", "/");
  jest.clearAllMocks();
  (api.restaurants as jest.Mock).mockResolvedValue([restaurant]);
  (api.dish as jest.Mock).mockResolvedValue(dish);
  (api.login as jest.Mock).mockResolvedValue(session);
});

test("browses and filters restaurants", async () => {
  const user = userEvent.setup();
  render(<App />);
  await user.click(screen.getByRole("link", { name: /explore restaurants/i }));
  expect(await screen.findByRole("heading", { name: "Spice Garden" })).toBeInTheDocument();
  await user.type(screen.getByLabelText("Search"), "Spice");
  await user.click(screen.getByRole("button", { name: "Apply filters" }));
  await waitFor(() => expect(api.restaurants).toHaveBeenLastCalledWith(expect.objectContaining({ q: "Spice" })));
});

test("protects the cart and returns to it after login", async () => {
  window.history.replaceState({}, "", "/cart");
  const user = userEvent.setup();
  render(<App />);
  expect(await screen.findByRole("heading", { name: "Log in" })).toBeInTheDocument();
  await user.click(screen.getByRole("button", { name: "Log in" }));
  expect(screen.getByRole("alert")).toHaveTextContent("Enter a valid email");
  await user.type(screen.getByLabelText("Email"), "demo@example.com");
  await user.type(screen.getByLabelText("Password"), "demo1234");
  await user.click(screen.getByRole("button", { name: "Log in" }));
  expect(await screen.findByRole("heading", { name: "Cart" })).toBeInTheDocument();
  expect(JSON.parse(localStorage.getItem("tabletrail.session") || "{}")).toEqual(session);
});

test("adds, updates and checks out a locally stored cart", async () => {
  localStorage.setItem("tabletrail.session", JSON.stringify(session));
  window.history.replaceState({}, "", "/dishes/1");
  const user = userEvent.setup();
  render(<App />);
  expect(await screen.findByRole("heading", { name: "Paneer Tikka" })).toBeInTheDocument();
  await user.click(screen.getByRole("button", { name: "Add to cart" }));
  expect(await screen.findByText("Added to your cart.")).toBeInTheDocument();
  await user.click(screen.getByRole("link", { name: "View cart" }));
  await user.click(screen.getByRole("button", { name: "Increase Paneer Tikka" }));
  expect(await screen.findByRole("heading", { name: "Total: $25.00" })).toBeInTheDocument();
  await user.click(screen.getByRole("link", { name: /checkout/i }));
  await user.click(screen.getByRole("button", { name: "Place order" }));
  expect(screen.getByRole("alert")).toHaveTextContent("delivery address");
  await user.type(screen.getByLabelText("Delivery address"), "12 Main Street");
  await user.click(screen.getByRole("button", { name: "Place order" }));
  expect(await screen.findByRole("heading", { name: "Order placed" })).toBeInTheDocument();
  expect(JSON.parse(localStorage.getItem("tabletrail.cart.1") || "{}").items).toEqual([]);
});
