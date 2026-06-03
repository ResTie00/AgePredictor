import { create } from 'zustand';
import { authAPI } from '../services/api';

function normalizeErrorData(data) {
  if (!data) return null;
  if (typeof data === 'string') return data;
  if (data.error) return data.error;
  if (data.message) return data.message;
  if (data.errors) {
    if (typeof data.errors === 'string') return data.errors;
    if (typeof data.errors === 'object') {
      const first = Object.values(data.errors)[0];
      return first || JSON.stringify(data.errors);
    }
  }
  return JSON.stringify(data);
}

export const useAuthStore = create((set) => ({
  user: null,
  token: localStorage.getItem('token') || null,
  loading: false,
  error: null,

  register: async (username, email, password, passwordConfirm) => {
    set({ loading: true, error: null });
    try {
      const response = await authAPI.register(username, email, password, passwordConfirm);
      const { token, userId, username: returnedUsername, email: returnedEmail } = response.data;
      const user = { id: userId, username: returnedUsername, email: returnedEmail };
      localStorage.setItem('token', token);
      localStorage.setItem('userId', userId);
      set({ user, token, loading: false });
      return response.data;
    } catch (error) {
      const msg = normalizeErrorData(error.response?.data) || 'Ошибка регистрации';
      set({ error: msg, loading: false });
      throw error;
    }
  },

  login: async (username, password) => {
    set({ loading: true, error: null });
    try {
      const response = await authAPI.login(username, password);
      const { token, userId, username: returnedUsername, email: returnedEmail } = response.data;
      const user = { id: userId, username: returnedUsername, email: returnedEmail };
      localStorage.setItem('token', token);
      localStorage.setItem('userId', userId);
      set({ user, token, loading: false });
      return response.data;
    } catch (error) {
      const msg = normalizeErrorData(error.response?.data) || 'Ошибка входа';
      set({ error: msg, loading: false });
      throw error;
    }
  },

  logout: () => {
    localStorage.removeItem('token');
    localStorage.removeItem('userId');
    set({ user: null, token: null, error: null });
  },

  clearError: () => set({ error: null }),
}));
