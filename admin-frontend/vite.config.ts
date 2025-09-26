import { defineConfig, loadEnv } from 'vite';
import vue from '@vitejs/plugin-vue';

export default defineConfig(({ mode }) => {
  const env = loadEnv(mode, process.cwd(), '');
  const apiBase = env.VITE_API_BASE_URL || 'http://localhost:8090/api';
  const targetOrigin = apiBase.replace(/\/$/, '').replace(/\/api$/, '');
  return {
    plugins: [vue()],
    optimizeDeps: {
      include: ['quill', 'quill-delta', '@vueup/vue-quill']
    },
    server: {
      port: 5173,
      proxy: {
        '/api': {
          target: targetOrigin,
          changeOrigin: true
        }
      }
    }
  }
});
