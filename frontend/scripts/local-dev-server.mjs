import react from '@vitejs/plugin-react';
import { createServer } from 'vite';

const server = await createServer({
  plugins: [react()],
  server: {
    host: '0.0.0.0',
    port: Number(process.env.PORT ?? 5173),
    proxy: {
      '/api': {
        target: process.env.VITE_PROXY_TARGET ?? 'http://localhost:8080',
        changeOrigin: true,
      },
    },
  },
});

await server.listen();
server.printUrls();

setInterval(() => undefined, 1_000_000);
