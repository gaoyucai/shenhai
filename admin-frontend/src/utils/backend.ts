import http from '../api/http';

function getBase(): string {
  const base = (http as any)?.defaults?.baseURL;
  if (base && typeof base === 'string' && base.length > 0) {
    return base.replace(/\/$/, '');
  }
  if (typeof window !== 'undefined' && window.location) {
    const origin = window.location.origin.replace(/\/$/, '');
    if (/^https?:\/\/localhost:5173$/i.test(origin)) {
      return 'http://localhost:8090/api';
    }
    return `${origin}/api`;
  }
  return 'http://localhost:8090/api';
}

export function getApiBaseUrl(): string {
  return getBase();
}

export function getAssetOrigin(): string {
  const base = getBase();
  if (/^https?:\/\//i.test(base)) {
    return base.replace(/\/$/, '').replace(/\/api$/i, '');
  }
  if (typeof window !== 'undefined' && window.location) {
    return window.location.origin;
  }
  return base.replace(/\/api$/i, '');
}

export function resolveAssetUrl(url?: string | null): string {
  if (!url) return '';
  if (/^https?:\/\//i.test(url)) return url;
  if (url.startsWith('//')) {
    if (typeof window !== 'undefined' && window.location) {
      return `${window.location.protocol}${url}`;
    }
    return `https:${url}`;
  }
  const normalized = url.startsWith('/') ? url : `/${url}`;
  if (normalized.startsWith('/uploads/') || normalized.startsWith('/upload/')) {
    const origin = getAssetOrigin();
    return `${origin}${normalized}`;
  }
  return normalized;
}
