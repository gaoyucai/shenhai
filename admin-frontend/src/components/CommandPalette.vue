<template>
  <el-dialog v-model="visible" :show-close="false" width="560px" top="10vh" custom-class="cmdp">
    <div class="input-row">
      <el-input v-model="q" placeholder="搜索命令或页面（例如：产品 / 刷新快照）" autofocus clearable />
    </div>
    <el-scrollbar max-height="360px">
      <el-menu :default-active="''" class="cmdp-menu">
        <el-menu-item v-for="c in filtered" :key="c.key" @click="run(c)">
          <span class="label">{{ c.label }}</span>
          <span class="hint" v-if="c.hint">{{ c.hint }}</span>
        </el-menu-item>
      </el-menu>
    </el-scrollbar>
  </el-dialog>
</template>

<script setup lang="ts">
import { ref, computed, watch, onMounted, onUnmounted } from 'vue';
import { useRouter } from 'vue-router';
import http from '../api/http';
import { useNotifyStore } from '../store/notify';

const props = defineProps<{ modelValue: boolean }>();
const emit = defineEmits(['update:modelValue']);
const visible = computed({ get: ()=> props.modelValue, set: v => emit('update:modelValue', v) });
const q = ref('');
const router = useRouter();
const notify = useNotifyStore();

interface Cmd { key: string; label: string; hint?: string; action: () => void; }
const cmds = ref<Cmd[]>([]);

function initCmds(){
  cmds.value = [
    { key:'goto:dashboard', label:'前往 仪表盘', action: ()=> router.push('/') },
    { key:'goto:products', label:'前往 产品管理', action: ()=> router.push('/products') },
    { key:'goto:categories', label:'前往 类目管理', action: ()=> router.push('/categories') },
    { key:'goto:solutions', label:'前往 解决方案', action: ()=> router.push('/solutions') },
    { key:'goto:quotes', label:'前往 报价管理', action: ()=> router.push('/quotes') },
    { key:'goto:admin-users', label:'前往 管理员用户', action: ()=> router.push('/users/admin') }
  ];
}
initCmds();

const filtered = computed(()=> {
  const s = q.value.trim().toLowerCase();
  if (!s) return cmds.value;
  return cmds.value.filter(c => c.label.toLowerCase().includes(s));
});

function run(c: Cmd){
  visible.value = false; q.value=''; c.action();
}

function onKey(e: KeyboardEvent){
  const mac = navigator.platform.toUpperCase().includes('MAC');
  if ((mac && e.metaKey && e.key.toLowerCase()==='k') || (!mac && e.ctrlKey && e.key.toLowerCase()==='k')){
    e.preventDefault(); visible.value = true;
  }
}
onMounted(()=> window.addEventListener('keydown', onKey));
onUnmounted(()=> window.removeEventListener('keydown', onKey));

watch(visible, v=> { if (v) setTimeout(()=> (document.querySelector('.cmdp input') as any)?.focus(), 20); });
</script>

<style scoped>
.cmdp :deep(.el-dialog__body) { padding: 8px; }
.input-row { padding: 4px 4px 8px; }
.cmdp-menu { border-right: none; }
.label { flex: 1; }
.hint { color: var(--text-muted); margin-left: 8px; font-size: 12px; }
</style>

