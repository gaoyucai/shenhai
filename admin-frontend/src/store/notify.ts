import { defineStore } from 'pinia';

export interface Notice {
  id: number;
  type: 'info'|'success'|'warning'|'error';
  title: string;
  message?: string;
  time: number;
}

export const useNotifyStore = defineStore('notify', {
  state: () => ({
    items: [] as Notice[],
    seq: 1,
    open: false
  }),
  actions: {
    add(n: Omit<Notice,'id'|'time'> & { time?: number }){
      const item: Notice = { id: this.seq++, time: Date.now(), type: n.type, title: n.title, message: n.message };
      this.items.unshift(item);
      if (this.items.length > 100) this.items.pop();
    },
    remove(id: number){ this.items = this.items.filter(i => i.id !== id); },
    clear(){ this.items = []; }
  }
});

