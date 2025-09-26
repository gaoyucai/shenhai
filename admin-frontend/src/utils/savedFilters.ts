export interface SavedFilterItem<T=any> {
  name: string;
  value: T;
  createdAt: number;
}

export function listSavedFilters<T=any>(key: string): SavedFilterItem<T>[] {
  try { return JSON.parse(localStorage.getItem(key) || '[]') as SavedFilterItem<T>[]; } catch { return []; }
}

export function saveFilter<T=any>(key: string, name: string, value: T){
  const items = listSavedFilters<T>(key).filter(i => i.name !== name);
  items.unshift({ name, value, createdAt: Date.now() });
  localStorage.setItem(key, JSON.stringify(items.slice(0, 20)));
}

export function removeFilter(key: string, name: string){
  const items = listSavedFilters(key).filter(i => i.name !== name);
  localStorage.setItem(key, JSON.stringify(items));
}

