import React, { FormEvent, ReactNode, useState } from "react";
import { BrowserRouter, Link, Navigate, Route, Routes, useLocation, useNavigate, useParams } from "react-router-dom";
import { api, errorMessage } from "./api";
import { AuthProvider, CartProvider, useAuth, useCart } from "./context";
import { useLoad } from "./hooks";
import { Dish, DishFilters, Restaurant, RestaurantFilters } from "./types";
import "./styles.css";

const money = (value: number) => "$" + value.toFixed(2);

function Header() {
  const { session, logout } = useAuth();
  const { cart } = useCart();
  const count = cart.items.reduce((sum, item) => sum + item.quantity, 0);
  return <header className="topbar">
    <div className="navwrap">
      <Link className="brand" to="/"><span className="brandmark">✳</span> TableTrail</Link>
      <nav aria-label="Main navigation">
        <Link to="/">Home</Link><Link to="/restaurants">Restaurants</Link><Link to="/dishes">Dishes</Link>
        {session ? <><Link to="/cart">Cart ({count})</Link><button className="navbutton" onClick={logout}>Log out</button></>
          : <Link className="navlogin" to="/login">Log in</Link>}
      </nav>
    </div>
  </header>;
}

function Layout() {
  return <><Header /><main className="container"><Routes>
    <Route path="/" element={<Home />} />
    <Route path="/restaurants" element={<Restaurants />} />
    <Route path="/restaurants/:id" element={<Menu />} />
    <Route path="/dishes" element={<Dishes />} />
    <Route path="/dishes/:id" element={<DishDetails />} />
    <Route path="/login" element={<Login />} />
    <Route path="/cart" element={<Protected><CartPage /></Protected>} />
    <Route path="/checkout" element={<Protected><Checkout /></Protected>} />
    <Route path="*" element={<NotFound />} />
  </Routes></main><footer>TableTrail · Fresh meals, closer to you.</footer></>;
}

function Home() {
  return <><section className="hero">
    <div><p className="eyebrow">YOUR LOCAL FOOD MARKET</p>
      <h1>Find your next<br />favorite meal.</h1>
      <p>Explore local kitchens, discover fresh dishes, and order in a few simple steps.</p>
      <Link className="primary" to="/restaurants">Explore restaurants →</Link>
    </div><div className="heroart" aria-hidden="true"><span>🍜</span></div>
  </section><section className="intro"><p className="eyebrow">EXPLORE</p><h2>Good food starts here</h2>
    <div className="grid"><Link className="card tile" to="/restaurants"><h3>Restaurants →</h3><p>Browse kitchens by cuisine and rating.</p></Link>
      <Link className="card tile" to="/dishes"><h3>Discover dishes →</h3><p>Find a meal by category, price, or diet.</p></Link></div>
  </section></>;
}

function PageTitle({ label, title, children }: { label: string; title: string; children?: ReactNode }) {
  return <div className="pagetitle"><p className="eyebrow">{label}</p><h1>{title}</h1>{children}</div>;
}
function State({ loading, error }: { loading: boolean; error: string }) {
  return loading ? <p role="status">Loading…</p> : error ? <p className="error" role="alert">{error}</p> : null;
}
function RestaurantCard({ restaurant: r }: { restaurant: Restaurant }) {
  return <Link className="card tile" to={"/restaurants/" + r.id}>
    <div className="cardart" aria-hidden="true">{r.cuisine === "Indian" ? "🍛" : r.cuisine === "Italian" ? "🍕" : "🥗"}</div>
    <div className="cardbody"><p className="eyebrow">{r.cuisine} · ★ {r.rating.toFixed(1)}</p><h2>{r.name}</h2><p>{r.description}</p><strong>View menu →</strong></div>
  </Link>;
}
function DishCard({ dish: d }: { dish: Dish }) {
  return <Link className="card tile" to={"/dishes/" + d.id}>
    <div className="cardart dishart" aria-hidden="true">🍽️</div>
    <div className="cardbody"><p className="eyebrow">{d.category} · {d.vegetarian ? "Vegetarian" : "Non-vegetarian"}</p>
      <h2>{d.name}</h2><p>{d.description}</p><strong>{money(d.price)} · Details →</strong></div>
  </Link>;
}
function Restaurants() {
  const [filters, setFilters] = useState<RestaurantFilters>({});
  const [q, setQ] = useState("");
  const [cuisine, setCuisine] = useState("");
  const [rating, setRating] = useState("");
  const result = useLoad(() => api.restaurants(filters), JSON.stringify(filters));
  function submit(e: FormEvent) { e.preventDefault(); setFilters({ q: q.trim(), cuisine, minRating: rating }); }
  return <><PageTitle label="KITCHEN DIRECTORY" title="Restaurants" />
    <form className="filters" onSubmit={submit}>
      <label>Search<input value={q} onChange={e => setQ(e.target.value)} placeholder="Name or cuisine" /></label>
      <label>Cuisine<select value={cuisine} onChange={e => setCuisine(e.target.value)}><option value="">All cuisines</option>
        {["Indian", "Italian", "Healthy"].map(c => <option key={c}>{c}</option>)}</select></label>
      <label>Minimum rating<select value={rating} onChange={e => setRating(e.target.value)}><option value="">Any rating</option>
        <option value="4.5">4.5+</option><option value="4.8">4.8+</option></select></label>
      <button className="primary">Apply filters</button>
    </form><State {...result} />
    {result.data && (result.data.length ? <div className="grid">{result.data.map(r => <RestaurantCard key={r.id} restaurant={r} />)}</div> : <p>No restaurants match your filters.</p>)}
  </>;
}

function DishFilterForm({ onApply }: { onApply: (filters: DishFilters) => void }) {
  const [q, setQ] = useState("");
  const [category, setCategory] = useState("");
  const [minPrice, setMin] = useState("");
  const [maxPrice, setMax] = useState("");
  const [veg, setVeg] = useState("");
  const [error, setError] = useState("");
  function submit(e: FormEvent) {
    e.preventDefault();
    if (minPrice && maxPrice && Number(minPrice) > Number(maxPrice)) { setError("Minimum price cannot exceed maximum price."); return; }
    setError(""); onApply({ q: q.trim(), category, minPrice, maxPrice, veg });
  }
  return <form className="filters" onSubmit={submit}>
    <label>Search dishes<input value={q} onChange={e => setQ(e.target.value)} placeholder="Dish name" /></label>
    <label>Category<select value={category} onChange={e => setCategory(e.target.value)}><option value="">All categories</option>
      {["Starter", "Main", "Dessert"].map(c => <option key={c}>{c}</option>)}</select></label>
    <label>Min price<input type="number" min="0" step="0.01" value={minPrice} onChange={e => setMin(e.target.value)} /></label>
    <label>Max price<input type="number" min="0" step="0.01" value={maxPrice} onChange={e => setMax(e.target.value)} /></label>
    <label>Diet<select value={veg} onChange={e => setVeg(e.target.value)}><option value="">All</option>
      <option value="true">Vegetarian</option><option value="false">Non-vegetarian</option></select></label>
    <button className="primary">Apply filters</button>{error && <p className="error" role="alert">{error}</p>}
  </form>;
}
function Menu() {
  const { id = "" } = useParams();
  const [filters, setFilters] = useState<DishFilters>({});
  const restaurant = useLoad(() => api.restaurant(id), id);
  const dishes = useLoad(() => api.restaurantDishes(id), id);
  const filtered = (dishes.data || []).filter(d =>
    (!filters.q || (d.name + " " + d.description).toLowerCase().includes(filters.q.toLowerCase())) &&
    (!filters.category || d.category === filters.category) &&
    (!filters.minPrice || d.price >= Number(filters.minPrice)) &&
    (!filters.maxPrice || d.price <= Number(filters.maxPrice)) &&
    (!filters.veg || d.vegetarian === (filters.veg === "true")));
  return <><State {...restaurant} />{restaurant.data && <>
    <PageTitle label={restaurant.data.cuisine + " · ★ " + restaurant.data.rating} title={restaurant.data.name}><p>{restaurant.data.description}</p></PageTitle>
    <DishFilterForm onApply={setFilters} /><State {...dishes} />
    {dishes.data && (filtered.length ? <div className="grid">{filtered.map(d => <DishCard key={d.id} dish={d} />)}</div> : <p>No dishes match your filters.</p>)}
  </>}</>;
}
function Dishes() {
  const [filters, setFilters] = useState<DishFilters>({});
  const result = useLoad(() => api.dishes(filters), JSON.stringify(filters));
  return <><PageTitle label="MENU EXPLORER" title="Discover dishes" /><DishFilterForm onApply={setFilters} /><State {...result} />
    {result.data && (result.data.length ? <div className="grid">{result.data.map(d => <DishCard key={d.id} dish={d} />)}</div> : <p>No dishes match your filters.</p>)}</>;
}
function DishDetails() {
  const { id = "" } = useParams();
  const result = useLoad(() => api.dish(id), id);
  const { session } = useAuth();
  const { add } = useCart();
  const navigate = useNavigate();
  const location = useLocation();
  const [quantity, setQuantity] = useState(1);
  const [message, setMessage] = useState("");
  const [error, setError] = useState("");
  async function addDish() {
    if (!session) { navigate("/login", { state: { from: location.pathname } }); return; }
    if (!result.data) return;
    try { await add(result.data, quantity); setMessage("Added to your cart."); setError(""); }
    catch (e) { setError(errorMessage(e)); }
  }
  return <><State {...result} />{result.data && <section className="detail card">
    <p className="eyebrow">{result.data.category} · {result.data.vegetarian ? "Vegetarian" : "Non-vegetarian"}</p>
    <h1>{result.data.name}</h1><p>{result.data.description}</p><h2>{money(result.data.price)}</h2>
    <label>Quantity<input type="number" min="1" max="99" value={quantity} onChange={e => setQuantity(Number(e.target.value))} /></label>
    <button className="primary" onClick={addDish}>Add to cart</button>
    {message && <p role="status">{message} <Link to="/cart">View cart</Link></p>}{error && <p role="alert" className="error">{error}</p>}
  </section>}</>;
}
function Protected({ children }: { children: ReactNode }) {
  const { session } = useAuth();
  const location = useLocation();
  return session ? <>{children}</> : <Navigate to="/login" replace state={{ from: location.pathname }} />;
}
function Login() {
  const { login, session } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  const [email, setEmail] = useState("");
  const [password, setPassword] = useState("");
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  async function submit(e: FormEvent) {
    e.preventDefault(); setError("");
    if (!/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(email.trim()) || !password) {
      setError("Enter a valid email and password."); return;
    }
    setBusy(true);
    try {
      await login(email.trim(), password);
      const from = (location.state as { from?: string } | null)?.from;
      navigate(from && from.startsWith("/") && !from.startsWith("//") ? from : "/restaurants", { replace: true });
    } catch (e) { setError(errorMessage(e)); } finally { setBusy(false); }
  }
  if (session) return <><PageTitle label="ACCOUNT" title={"Welcome, " + session.user.name} /><Link to="/cart">Open your cart →</Link></>;
  return <section className="detail card"><PageTitle label="ACCOUNT" title="Log in" />
    <form className="stack" onSubmit={submit} noValidate>
      <label>Email<input type="email" autoComplete="email" value={email} onChange={e => setEmail(e.target.value)} /></label>
      <label>Password<input type="password" autoComplete="current-password" value={password} onChange={e => setPassword(e.target.value)} /></label>
      {error && <p className="error" role="alert">{error}</p>}
      <button className="primary" disabled={busy}>{busy ? "Logging in…" : "Log in"}</button>
    </form><p className="hint">Demo: demo@example.com / demo1234</p>
  </section>;
}
function CartPage() {
  const { cart, update, remove } = useCart();
  const [error, setError] = useState("");
  const [busy, setBusy] = useState(false);
  async function action(fn: () => Promise<void>) {
    setBusy(true); setError("");
    try { await fn(); } catch (e) { setError(errorMessage(e)); } finally { setBusy(false); }
  }
  return <><PageTitle label="YOUR ORDER" title="Cart" />
    {error && <p className="error" role="alert">{error}</p>}
    {cart.items.length === 0 ? <p>Your cart is empty. <Link to="/restaurants">Browse restaurants →</Link></p> :
      <section className="card detail wide">{cart.items.map(item => <div className="cartrow" key={item.id}>
        <div><h3>{item.dish.name}</h3><p>{money(item.dish.price)} each</p></div>
        <div className="actions"><button disabled={busy || item.quantity <= 1} onClick={() => action(() => update(item.id, item.quantity - 1))} aria-label={"Decrease " + item.dish.name}>−</button>
          <span>{item.quantity}</span><button disabled={busy || item.quantity >= 99} onClick={() => action(() => update(item.id, item.quantity + 1))} aria-label={"Increase " + item.dish.name}>+</button>
          <button disabled={busy} onClick={() => action(() => remove(item.id))}>Remove</button></div>
      </div>)}<h2>Total: {money(cart.total)}</h2><Link className="primary" to="/checkout">Checkout →</Link></section>}
  </>;
}
function Checkout() {
  const { cart, checkout } = useCart();
  const [address, setAddress] = useState("");
  const [error, setError] = useState("");
  const [orderId, setOrderId] = useState<number | null>(null);
  const [busy, setBusy] = useState(false);
  async function submit(e: FormEvent) {
    e.preventDefault();
    if (address.trim().length < 5) { setError("Enter a delivery address of at least 5 characters."); return; }
    setBusy(true); setError("");
    try { const order = await checkout(address); setOrderId(order.id); }
    catch (e) { setError(errorMessage(e)); } finally { setBusy(false); }
  }
  if (orderId !== null) return <section className="detail card"><h1>Order placed</h1><p role="status">Your order #{orderId} is confirmed.</p><Link to="/restaurants">Browse restaurants →</Link></section>;
  if (!cart.items.length) return <><PageTitle label="CHECKOUT" title="Your cart is empty" /><Link to="/restaurants">Browse restaurants →</Link></>;
  return <section className="detail card"><PageTitle label="CHECKOUT" title="Delivery details" />
    <form className="stack" onSubmit={submit} noValidate>
      <label>Delivery address<textarea value={address} onChange={e => setAddress(e.target.value)} /></label>
      <p>Total: <strong>{money(cart.total)}</strong></p>
      {error && <p className="error" role="alert">{error}</p>}
      <button className="primary" disabled={busy}>{busy ? "Placing order…" : "Place order"}</button>
    </form></section>;
}
function NotFound() {
  return <><PageTitle label="404" title="Page not found" /><Link to="/">Return home →</Link></>;
}

export default function App() {
  return <BrowserRouter future={{ v7_startTransition: true, v7_relativeSplatPath: true }}><AuthProvider><CartProvider><Layout /></CartProvider></AuthProvider></BrowserRouter>;
}
