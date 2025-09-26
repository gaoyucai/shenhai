import axios from 'axios';
import { useAuthStore } from '../store/auth';

function inferApiBase(): string {
  const envBase = (typeof import.meta !== 'undefined' && (import.meta as any).env?.VITE_API_BASE_URL) || '';
  if (envBase && envBase.trim().length > 0) return envBase.replace(/\/$/, '');
  try {
    const origin = window.location.origin.replace(/\/$/, '');
    if (/^https?:\/\/localhost:5173$/i.test(origin)) {
      return 'http://localhost:8090/api';
    }
    return `${origin}/api`;
  } catch {
    return 'http://localhost:8090/api';
  }
}

const API_BASE = inferApiBase();

const http = axios.create({
  baseURL: API_BASE
});

http.interceptors.request.use((config) => {
  const auth = useAuthStore();
  if (auth.token) {
    config.headers = config.headers || {};
    (config.headers as any)['Authorization'] = `Bearer ${auth.token}`;
  }
  return config;
});

http.interceptors.response.use((res) => res, (err) => {
  if (err.response && err.response.status === 401) {
    const auth = useAuthStore();
    auth.logout();
    window.location.href = '/login';
  }
  if (err.response && err.response.status === 403) {
    try { (window as any).ElMessage && (window as any).ElMessage.error('无权限或未登录，请先登录后台'); } catch {}
  }
  return Promise.reject(err);
});

export default http;
