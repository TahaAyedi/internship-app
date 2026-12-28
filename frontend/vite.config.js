import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// npm run dev : /api est transmis au backend, comme avec nginx
export default defineConfig({
  plugins: [react()],
  server: { proxy: { '/api': 'http://localhost:8080' } },
});
