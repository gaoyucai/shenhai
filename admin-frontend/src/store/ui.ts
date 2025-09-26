import { defineStore } from 'pinia';

type Theme = 'light' | 'dark';

export const useUIStore = defineStore('ui', {
  state: () => ({
    theme: (localStorage.getItem('theme') as Theme) || 'dark'
  }),
  actions: {
    applyTheme() {
      const el = document.documentElement;
      el.setAttribute('data-theme', this.theme);
    },
    toggleTheme() {
      this.theme = this.theme === 'dark' ? 'light' : 'dark';
      localStorage.setItem('theme', this.theme);
      this.applyTheme();
    }
  }
});

