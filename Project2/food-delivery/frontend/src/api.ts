import { CartItem, Dish, DishFilters, Restaurant, RestaurantFilters, Session } from "./types";

const base = (process.env.REACT_APP_API_URL || "http://localhost:3001").replace(/\/$/, "");

export class ApiError extends Error {
  status: number;
  constructor(status: number, message: string) {
    super(message);
    this.status = status;
  }
}

export async function request<T>(path: string, options: RequestInit = {}): Promise<T> {
  const headers = new Headers(options.headers);
  if (options.body) headers.set("Content-Type", "application/json");
  const response = await fetch(base + path, { ...options, headers });
  if (!response.ok) {
    let message = "Request failed (" + response.status + ")";
    try {
      const body = await response.json();
      if (body.message) message = body.message;
    } catch { /* Keep the HTTP status if the response is not JSON. */ }
    throw new ApiError(response.status, message);
  }
  return response.json() as Promise<T>;
}

function query(values: Record<string, string | undefined>): string {
  const params = new URLSearchParams();
  Object.entries(values).forEach(([key, value]) => {
    if (value) params.set(key, value);
  });
  const result = params.toString();
  return result ? "?" + result : "";
}

export const api = {
  async restaurants(filters: RestaurantFilters = {}): Promise<Restaurant[]> {
    const all = await request<Restaurant[]>("/restaurants");
    const search = filters.q?.toLowerCase() || "";
    return all.filter(r =>
      (r.name + " " + r.cuisine).toLowerCase().includes(search) &&
      (!filters.cuisine || r.cuisine === filters.cuisine) &&
      (!filters.minRating || r.rating >= Number(filters.minRating)));
  },
  restaurant: (id: string) => request<Restaurant>("/restaurants/" + encodeURIComponent(id)),
  restaurantDishes: (id: string) => request<Dish[]>("/dishes" + query({ restaurantId: id })),
  async dishes(filters: DishFilters = {}): Promise<Dish[]> {
    const all = await request<Dish[]>("/dishes");
    return all.filter(d => (!filters.q || (d.name + " " + d.description).toLowerCase().includes(filters.q.toLowerCase())) &&
      (!filters.category || d.category === filters.category) &&
      (!filters.minPrice || d.price >= Number(filters.minPrice)) &&
      (!filters.maxPrice || d.price <= Number(filters.maxPrice)) &&
      (!filters.veg || d.vegetarian === (filters.veg === "true")));
  },
  dish: (id: string) => request<Dish>("/dishes/" + encodeURIComponent(id)),
  login: (email: string, password: string) => request<Session>("/auth/login", {
    method: "POST", body: JSON.stringify({ email, password })
  })
};

export function errorMessage(error: unknown): string {
  return error instanceof Error ? error.message : "Something went wrong. Please try again.";
}

export function cartTotal(items: CartItem[]): number {
  return Math.round(items.reduce((sum, item) => sum + item.dish.price * item.quantity, 0) * 100) / 100;
}
