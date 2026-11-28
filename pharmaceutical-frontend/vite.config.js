import react from '@vitejs/plugin-react'
import { defineConfig } from 'vite'

// https://vite.dev/config/
export default defineConfig({
  server: {
    proxy: {
      '/users': { target: 'http://localhost:8090', changeOrigin: true },
      '/auth': { target: 'http://localhost:8090', changeOrigin: true },
      '/medicines': { target: 'http://localhost:8090', changeOrigin: true },
      '/orders': { target: 'http://localhost:8090', changeOrigin: true },
    },
  },
  devtools: {
    // Remove this `apply` property to enable devtools for build as well
    apply: 'serve',
  },
  plugins: [react()],
})
