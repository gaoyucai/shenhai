<template>
  <div>
    <el-button size="small" type="primary" plain @click="open = true" round>
      <el-icon><Operation /></el-icon>
      列显示
    </el-button>
    <el-dialog v-model="open" title="选择显示的列" width="520px">
      <div class="picker">
        <el-input v-model="search" placeholder="搜索列名" clearable class="mb8" />
        <div class="ops mb8">
          <el-button size="small" @click="selectAll">全选</el-button>
          <el-button size="small" @click="selectNone">全不选</el-button>
          <el-button size="small" @click="restore">恢复默认</el-button>
        </div>
        <el-scrollbar max-height="320px">
          <div class="grid">
            <el-checkbox-group v-model="localSelected">
              <el-checkbox v-for="c in filtered" :key="c.prop" :label="c.prop">{{ c.label }}</el-checkbox>
            </el-checkbox-group>
          </div>
        </el-scrollbar>
      </div>
      <template #footer>
        <el-button @click="open=false">取消</el-button>
        <el-button type="primary" @click="apply">应用</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, watch } from 'vue';
import { Operation } from '@element-plus/icons-vue';

interface Col { prop: string; label: string }
const props = defineProps<{ columns: Col[]; modelValue: string[]; defaults?: string[] }>();
const emit = defineEmits(['update:modelValue']);
const open = ref(false);
const search = ref('');
const localSelected = ref<string[]>([]);

watch(()=> props.modelValue, (v)=> { localSelected.value = [...(v||[])]; }, { immediate: true });
const filtered = computed(()=> {
  const s = search.value.trim().toLowerCase();
  if (!s) return props.columns;
  return props.columns.filter(c => c.label.toLowerCase().includes(s) || c.prop.toLowerCase().includes(s));
});
function selectAll(){ localSelected.value = props.columns.map(c=>c.prop); }
function selectNone(){ localSelected.value = []; }
function restore(){ localSelected.value = props.defaults && props.defaults.length ? [...props.defaults] : props.columns.map(c=>c.prop); }
function apply(){ emit('update:modelValue', [...localSelected.value]); open.value=false; }
</script>

<style scoped>
.picker { display: flex; flex-direction: column; }
.grid { display: grid; grid-template-columns: repeat(2, minmax(160px, 1fr)); gap: 6px 16px; }
.ops { display: flex; gap: 8px; }
</style>
