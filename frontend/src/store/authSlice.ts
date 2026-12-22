import { createSlice, PayloadAction } from '@reduxjs/toolkit';

export interface AgriUser {
  id: number;
  fullName: string;
  email: string;
  active: boolean;
  roles: string[];
}

export interface CartItem {
  productId: number;
  name: string;
  unitPrice: number;
  wholesalePrice: number;
  minWholesaleQty: number;
  quantity: number;
}

interface AuthState {
  token: string | null;
  user: AgriUser | null;
  cart: CartItem[];
  darkMode: boolean;
}

const savedUser = localStorage.getItem('ac_user');

const initialState: AuthState = {
  token: localStorage.getItem('ac_token'),
  user: savedUser ? JSON.parse(savedUser) : null,
  cart: [],
  darkMode: localStorage.getItem('ac_theme') !== 'light',
};

const authSlice = createSlice({
  name: 'auth',
  initialState,
  reducers: {
    setAuth(state, action: PayloadAction<{ accessToken: string; user: AgriUser }>) {
      state.token = action.payload.accessToken;
      state.user = action.payload.user;
      localStorage.setItem('ac_token', action.payload.accessToken);
      localStorage.setItem('ac_user', JSON.stringify(action.payload.user));
    },
    addToCart(state, action: PayloadAction<CartItem>) {
      const existing = state.cart.find((i) => i.productId === action.payload.productId);
      if (existing) {
        existing.quantity += action.payload.quantity;
      } else {
        state.cart.push(action.payload);
      }
    },
    clearCart(state) {
      state.cart = [];
    },
    toggleTheme(state) {
      state.darkMode = !state.darkMode;
      localStorage.setItem('ac_theme', state.darkMode ? 'dark' : 'light');
    },
    logout(state) {
      state.token = null;
      state.user = null;
      state.cart = [];
      localStorage.removeItem('ac_token');
      localStorage.removeItem('ac_user');
    },
  },
});

export const { setAuth, addToCart, clearCart, toggleTheme, logout } = authSlice.actions;
export default authSlice.reducer;
