import axios from 'axios';

const SERVER_URL = process.env.REACT_APP_API_URL || 'https://localhost:8443';
const API_PATH = '/api/v1';
const API_BASE_URL = `${SERVER_URL}${API_PATH}`;

const api = axios.create({
  baseURL: API_BASE_URL,
  withCredentials: true,
  headers: {
    'Content-Type': 'application/json',
  },
  xsrfCookieName: 'XSRF-TOKEN',
  xsrfHeaderName: 'X-XSRF-TOKEN'
});

api.interceptors.request.use((config) => {
  return config;
}, error => {
        return Promise.reject(error);
      }
);

// On 401/403 remove auth and redirect to login
api.interceptors.response.use(
  response => response,
  error => {
    const status = error?.response?.status;
    if (status === 401 || status === 403) {
      localStorage.removeItem('user');
      // navigate to login page (adjust path if needed)
      if (typeof window !== 'undefined') {
        window.location.href = '/login';
      }
    }
    return Promise.reject(error);
  }
);

export const authService = {
  // signUp can remain user creation endpoint or adjust if you have a dedicated auth/register route
  signUp: async (userData) => {
      const response = await api.post('/auth/signup', { ...userData });
      return response.data;
    },

  // Real login: POST to auth endpoint, expect { token, user } (adjust if backend differs)
  signIn: async (email, password) => {
    const response = await api.post('/auth/login', { email, password });
    const data = response.data;
    if (data?.token) {
      // store token and user info for subsequent requests
      localStorage.setItem('user', JSON.stringify(data));
    }
    // return user object or full server response depending on your backend
    return data.user ?? data;
  },

  signOut: async () => {
    try {
      await api.post('/auth/logout'); // backend can clear cookies / revoke tokens
    } finally {
      localStorage.removeItem('user');
    }
  }
};

export const userService = {
  getAllUsers: async () => {
    const response = await api.get('/users');
    return response.data;
  },

  getUserById: async (id) => {
    const response = await api.get(`/users/${id}`);
    return response.data;
  },

  updateUser: async (id, userData) => {
    const response = await api.put(`/users/${id}`, userData);
    return response.data;
  },

  deleteUser: async (id) => {
    await api.delete(`/users/${id}`);
  },
};

export default api;