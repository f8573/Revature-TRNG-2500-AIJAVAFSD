import React, { createContext, ReactNode, useContext, useEffect, useState } from "react";
import { api, cartTotal } from "./api";
import { Cart, CartItem, Dish, Order, Session } from "./types";

const SESSION_KEY = "tabletrail.session";
function read<T>(key: string): T | null {
  try {
    const value = localStorage.getItem(key);
    return value ? JSON.parse(value) as T : null;
  } catch { return null; }
}
function save(key: string, value: unknown) {
  if (value === null) localStorage.removeItem(key);
  else localStorage.setItem(key, JSON.stringify(value));
}

interface AuthState {
  session: Session | null;
  login: (email: string, password: string) => Promise<void>;
  logout: () => void;
}
const AuthContext = createContext<AuthState | undefined>(undefined);

export function AuthProvider({ children }: { children: ReactNode }) {
  const [session, setSession] = useState<Session | null>(() => {
    const stored = read<Session>(SESSION_KEY);
    return stored?.user?.id ? stored : null;
  });

  async function login(email: string, password: string) {
    const next = await api.login(email, password);
    save(SESSION_KEY, next);
    setSession(next);
  }
  function logout() {
    save(SESSION_KEY, null);
    setSession(null);
  }
  return <AuthContext.Provider value={{ session, login, logout }}>{children}</AuthContext.Provider>;
}

export function useAuth() {
  const value = useContext(AuthContext);
  if (!value) throw new Error("AuthProvider is required");
  return value;
}

interface CartState {
  cart: Cart;
  add: (dish: Dish, quantity: number) => Promise<void>;
  update: (id: number, quantity: number) => Promise<void>;
  remove: (id: number) => Promise<void>;
  checkout: (address: string) => Promise<Order>;
}
const CartContext = createContext<CartState | undefined>(undefined);
const empty: Cart = { items: [], total: 0 };
const withTotal = (items: CartItem[]): Cart => ({ items, total: cartTotal(items) });

export function CartProvider({ children }: { children: ReactNode }) {
  const { session } = useAuth();
  const [cart, setCart] = useState<Cart>(empty);
  const key = session ? "tabletrail.cart." + session.user.id : "";

  useEffect(() => {
    setCart(key ? read<Cart>(key) || empty : empty);
  }, [key]);

  function store(items: CartItem[]) {
    if (!key) throw new Error("Please log in first.");
    const next = withTotal(items);
    save(key, next);
    setCart(next);
  }
  function validateQuantity(quantity: number) {
    if (!Number.isInteger(quantity) || quantity < 1 || quantity > 99)
      throw new Error("Choose a quantity from 1 to 99.");
  }
  async function add(dish: Dish, quantity: number) {
    validateQuantity(quantity);
    const existing = cart.items.find(item => item.dish.id === dish.id);
    if (existing) validateQuantity(existing.quantity + quantity);
    store(existing
      ? cart.items.map(item => item.id === existing.id ? { ...item, quantity: item.quantity + quantity } : item)
      : [...cart.items, { id: dish.id, dish, quantity }]);
  }
  async function update(id: number, quantity: number) {
    validateQuantity(quantity);
    store(cart.items.map(item => item.id === id ? { ...item, quantity } : item));
  }
  async function remove(id: number) {
    store(cart.items.filter(item => item.id !== id));
  }
  async function checkout(address: string): Promise<Order> {
    if (!cart.items.length) throw new Error("Your cart is empty.");
    if (address.trim().length < 5) throw new Error("Enter a delivery address of at least 5 characters.");
    const order = { id: Date.now(), total: cart.total, deliveryAddress: address.trim(), status: "PLACED" };
    store([]);
    return order;
  }
  return <CartContext.Provider value={{ cart, add, update, remove, checkout }}>{children}</CartContext.Provider>;
}

export function useCart() {
  const value = useContext(CartContext);
  if (!value) throw new Error("CartProvider is required");
  return value;
}
