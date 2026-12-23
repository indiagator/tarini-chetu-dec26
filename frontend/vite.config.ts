import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// The browser talks to one address; Vite passes /api on to Spring Boot.
export default defineConfig({
  plugins: [react()],
  server: { port: 5180, proxy: { '/api': 'http://localhost:8090' } },
})
