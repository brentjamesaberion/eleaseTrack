import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

export default defineConfig({
  plugins: [react()],
  server: {
    // Lets a VS Code port-forwarding link (https://....devtunnels.ms) open the app,
    // so someone on another device or in another country can use it.
    allowedHosts: ['.devtunnels.ms'],

    // When the React app asks for "/api/...", Vite passes the request on to the
    // Spring Boot backend at localhost:8080 and hands the answer back.
    proxy: {
      '/api': 'http://localhost:8080',
    },
  },
})
