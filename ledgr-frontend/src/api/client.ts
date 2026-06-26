import axios from 'axios';

export const TOKEN_KEY = 'ledgr.token';

const client = axios.create({
  baseURL: import.meta.env.VITE_API_URL ?? '/api',
  headers: { 'Content-Type': 'application/json' },
});

client.interceptors.request.use((config) => {
  const token = localStorage.getItem(TOKEN_KEY);
  if (token) {
    config.headers.Authorization = `Bearer ${token}`;
  }
  return config;
});

client.interceptors.response.use(
  (response) => response,
  (error) => {
    if (error.response?.status === 401 && !window.location.pathname.startsWith('/login')) {
      localStorage.removeItem(TOKEN_KEY);
      window.location.assign('/login');
    }
    return Promise.reject(error);
  },
);

/** Extracts a readable message from an API error for display. */
export function errorMessage(error: unknown): string {
  if (axios.isAxiosError(error)) {
    const data = error.response?.data as { message?: string; errors?: Record<string, string> } | undefined;
    if (data?.errors) {
      return Object.values(data.errors).join('. ');
    }
    if (data?.message) {
      return data.message;
    }
    if (!error.response) {
      return 'No se pudo conectar con el servidor';
    }
  }
  return 'Algo salió mal. Inténtalo de nuevo.';
}

export default client;
