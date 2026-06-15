import { defineConfig } from 'vite'

export default defineConfig({
  root: './public',
  server: {
    port: 8081,
    proxy: {
      '/api': {
        target: 'http://localhost:8080',
        changeOrigin: true
      }
    }
  }
})