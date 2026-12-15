import { api, ApiError, cartTotal } from "./api";

class TestHeaders {
  values = new Map<string, string>();
  constructor() {}
  set(key: string, value: string) { this.values.set(key, value); }
  get(key: string) { return this.values.get(key); }
}
beforeEach(() => {
  global.Headers = TestHeaders as unknown as typeof Headers;
  global.fetch = jest.fn();
});

test("filters the mock restaurant and dish catalogs", async () => {
  (fetch as jest.Mock).mockResolvedValueOnce({ ok: true, json: async () => [
    { id: 1, name: "Spice Garden", cuisine: "Indian", rating: 4.8 },
    { id: 2, name: "Basil", cuisine: "Italian", rating: 4.6 }
  ] }).mockResolvedValueOnce({ ok: true, json: async () => [
    { id: 1, name: "Paneer", description: "Grilled", category: "Starter", price: 12.5, vegetarian: true },
    { id: 2, name: "Chicken", description: "Rice", category: "Main", price: 18, vegetarian: false }
  ] });
  expect(await api.restaurants({ q: "Spice", minRating: "4.7" })).toHaveLength(1);
  expect(await api.dishes({ veg: "true", maxPrice: "13" })).toHaveLength(1);
});

test("posts credentials to the mock login endpoint", async () => {
  (fetch as jest.Mock).mockResolvedValue({ ok: true, json: async () => ({ user: { id: 1 } }) });
  await api.login("demo@example.com", "demo1234");
  expect(fetch).toHaveBeenCalledWith(expect.stringContaining("/auth/login"),
    expect.objectContaining({ method: "POST", body: JSON.stringify({ email: "demo@example.com", password: "demo1234" }) }));
});

test("preserves HTTP error messages", async () => {
  (fetch as jest.Mock).mockResolvedValue({ ok: false, status: 404, json: async () => ({ message: "Dish not found" }) });
  await expect(api.dish("99")).rejects.toMatchObject({ status: 404, message: "Dish not found" } as ApiError);
});

test("calculates cart totals to cents", () => {
  const items = [{ id: 1, quantity: 2, dish: { id: 1, restaurantId: 1, name: "Bowl", description: "", category: "Main", price: 12.5, vegetarian: true } }];
  expect(cartTotal(items)).toBe(25);
});
