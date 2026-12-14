import { defineConfig } from 'vite'
import vue from '@vitejs/plugin-vue'

export default defineConfig({
  plugins: [vue()],
  // Samo za npm run dev; u Docker-u isto radi nginx.conf.
  server: { proxy: { '/api': 'http://localhost:8080' } },
})
