import { ref, watch } from 'vue';

export function useCrossPageSelection(storageKey: string){
  const selectedIds = ref<Set<number>>(new Set<number>());
  try{
    const raw = localStorage.getItem(storageKey);
    if (raw){ selectedIds.value = new Set<number>(JSON.parse(raw)); }
  }catch{}

  function persist(){
    try{ localStorage.setItem(storageKey, JSON.stringify(Array.from(selectedIds.value))); }catch{}
  }

  function isSelected(id: number){ return selectedIds.value.has(id); }
  function toggle(id: number, val: boolean){
    if (val) selectedIds.value.add(id); else selectedIds.value.delete(id);
    persist();
  }
  function clear(){ selectedIds.value.clear(); persist(); }
  function ids(){ return Array.from(selectedIds.value); }

  // sync selection on table load
  function syncTableSelection(table: any, rows: any[], rowKey: string = 'id'){
    if (!table) return;
    // Clear current selection first
    table.clearSelection && table.clearSelection();
    rows.forEach(r => {
      const id = Number(r[rowKey]);
      if (selectedIds.value.has(id)) table.toggleRowSelection && table.toggleRowSelection(r, true);
    });
  }

  return { selectedIds, isSelected, toggle, clear, ids, syncTableSelection };
}

