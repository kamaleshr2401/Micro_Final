// vite.config.js
import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: {
    port: 3000,       // 👈 sets dev server port
    open: true        // optional: auto-open browser
  }
});
