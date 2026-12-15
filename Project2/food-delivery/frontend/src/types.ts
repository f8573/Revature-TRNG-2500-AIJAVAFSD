export interface Restaurant {
  id: number;
  name: string;
  cuisine: string;
  rating: number;
  description: string;
}

export interface Dish {
  id: number;
  restaurantId: number;
  name: string;
  description: string;
  category: string;
  price: number;
  vegetarian: boolean;
}

export interface User {
  id: number;
  name: string;
  email: string;
}

export interface Session {
  user: User;
}

export interface CartItem {
  id: number;
  dish: Dish;
  quantity: number;
}

export interface Cart {
  items: CartItem[];
  total: number;
}

export interface Order {
  id: number;
  total: number;
  deliveryAddress: string;
  status: string;
}

export interface DishFilters {
  q?: string;
  category?: string;
  minPrice?: string;
  maxPrice?: string;
  veg?: string;
}

export interface RestaurantFilters {
  q?: string;
  cuisine?: string;
  minRating?: string;
}
