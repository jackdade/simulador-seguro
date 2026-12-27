import { defineConfig } from 'vite';
import react from '@vitejs/plugin-react';

export default defineConfig({
  plugins: [react()],
  server: { proxy: { '/api': 'http://localhost:8080' } },
  // O Spring Boot serve a tela pronta, então tudo roda em um endereço só.
  build: { outDir: '../backend/src/main/resources/static', emptyOutDir: true },
});
