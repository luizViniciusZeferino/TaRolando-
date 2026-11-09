import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// O proxy faz o navegador ver front e API na mesma origem durante o dev,
// então /auth e /api saem daqui direto para o Spring na 8080.
// As fotos vêm direto do Supabase Storage, sem passar pelo proxy.
export default defineConfig({
  plugins: [react()],
  server: {
    port: 5173,
    proxy: {
      '/auth': 'http://localhost:8080',
      '/api': 'http://localhost:8080'
    }
  }
})
