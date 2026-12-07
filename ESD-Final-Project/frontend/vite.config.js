import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

// Google sign-in and the backend's CORS rule both expect exactly http://localhost:5173.
export default defineConfig({
  plugins: [react()],
  server: { port: 5173, strictPort: true },
});
