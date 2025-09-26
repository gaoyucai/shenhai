import { createApp } from 'vue';
import { createPinia } from 'pinia';
import ElementPlus from 'element-plus';
import 'element-plus/dist/index.css';
import * as ElementPlusIconsVue from '@element-plus/icons-vue';

import App from './App.vue';
import router from './router';
import './styles/theme.css';
import { useUIStore } from './store/ui';
import { useBrandStore } from './store/brand';
import http from './api/http';
import '@vueup/vue-quill/dist/vue-quill.snow.css';
import QuillImport from 'quill';

// Ensure Quill is available globally for @vueup/vue-quill (ESM/CJS compatibility)
const QuillAny: any = (QuillImport as any)?.default || (QuillImport as any);
(window as any).Quill = QuillAny;

const app = createApp(App);

app.use(createPinia());
app.use(router);
app.use(ElementPlus);

for (const [key, component] of Object.entries(ElementPlusIconsVue)) {
  app.component(key, component);
}

app.mount('#app');

// Apply theme on boot
const ui = useUIStore();
ui.applyTheme();

// Apply brand primary color on boot if stored
const brand = useBrandStore();
if (brand.primaryColor) {
  document.documentElement.style.setProperty('--brand-primary', brand.primaryColor);
}

// 移除已下线的 /admin/settings 拉取，避免产生 404 噪音
