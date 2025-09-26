import { defineStore } from 'pinia';

export const useBrandStore = defineStore('brand', {
  state: () => ({
    appName: localStorage.getItem('brand:appName') || '',
    brandSubtitle: localStorage.getItem('brand:subtitle') || '',
    logoUrl: localStorage.getItem('brand:logo') || '',
    primaryColor: localStorage.getItem('brand:primary') || '',
    pageTitle: localStorage.getItem('brand:title') || '',
    faviconUrl: localStorage.getItem('brand:favicon') || ''
  }),
  actions: {
    setBranding(p: { appName?: string; brandSubtitle?: string; logoUrl?: string; primaryColor?: string }){
      if (p.appName !== undefined){ this.appName = p.appName; localStorage.setItem('brand:appName', this.appName); }
      if (p.brandSubtitle !== undefined){ this.brandSubtitle = p.brandSubtitle; localStorage.setItem('brand:subtitle', this.brandSubtitle); }
      if (p.logoUrl !== undefined){ this.logoUrl = p.logoUrl; localStorage.setItem('brand:logo', this.logoUrl); }
      if (p.primaryColor !== undefined){ this.primaryColor = p.primaryColor; localStorage.setItem('brand:primary', this.primaryColor); }
      if (p.primaryColor){ document.documentElement.style.setProperty('--brand-primary', p.primaryColor); }
    },
    setMeta(p: { pageTitle?: string; faviconUrl?: string }){
      if (p.pageTitle !== undefined){ this.pageTitle = p.pageTitle; localStorage.setItem('brand:title', this.pageTitle); document.title = this.pageTitle || document.title; }
      if (p.faviconUrl !== undefined){ this.faviconUrl = p.faviconUrl; localStorage.setItem('brand:favicon', this.faviconUrl); this.applyFavicon(); }
    },
    applyFavicon(){
      if (!this.faviconUrl) return;
      let link = document.querySelector<HTMLLinkElement>('link[rel="icon"]');
      if (!link){ link = document.createElement('link'); link.rel = 'icon'; document.head.appendChild(link); }
      link.href = this.faviconUrl;
    }
  }
});
