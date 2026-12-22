import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';
import tailwindcss from '@tailwindcss/vite';

export default defineConfig({
  plugins: [react(), tailwindcss()],
  server: {
    port: 5192,
    strictPort: true,
    proxy: {
      '/api': { target: 'http://localhost:8104', changeOrigin: true },
      '/ws-agriconnect': { target: 'ws://localhost:8104', ws: true },
    },
  },
  test: {
    environment: 'jsdom',
    globals: true,
    setupFiles: ['./src/tests/setup.ts'],
  },
});
