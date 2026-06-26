/// <reference types="vitest/config" />
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      // Avoids CORS in development: the backend runs on :8080
      '/api': 'http://localhost:8080',
    },
  },
  preview: {
    host: '0.0.0.0',
    allowedHosts: [
      'incredible-harmony-production-ded6.up.railway.app',
      'ledgr.cristiansg.dev',
    ],
  },
  test: {
    environment: 'jsdom',
    globals: true,
    setupFiles: ['./tests/setup.ts'],
    include: ['tests/**/*.test.{ts,tsx}'],
  },
});
