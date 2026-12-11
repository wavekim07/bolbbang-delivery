import { defineConfig } from 'vite'
import react from '@vitejs/plugin-react'

// 개발 중에는 /api, /r 요청을 로컬 Tomcat(8080)으로 넘김
export default defineConfig({
  plugins: [react()],
  server: {
    proxy: {
      '/api': 'http://localhost:8080',
      '^/r/': 'http://localhost:8080', // /recap 까지 넘기지 않게 /r/ 로만
      '/admin': 'http://localhost:8080',
    },
  },
})
