<template>
  <div class="clock">
    <div class="date">{{ dateZh }}</div>
    <div class="time">{{ timeZh }}</div>
  </div>
  
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted, computed } from 'vue';

const now = ref<Date>(new Date());
let t: any;
onMounted(()=>{ t = setInterval(()=> now.value = new Date(), 1000); });
onUnmounted(()=>{ if(t) clearInterval(t); });

function pad2(n:number){ return n<10? '0'+n : ''+n; }
const dateZh = computed(()=> {
  const d = now.value;
  return `${d.getFullYear()}年${d.getMonth()+1}月${d.getDate()}日`;
});
const timeZh = computed(()=> {
  const d = now.value;
  return `${pad2(d.getHours())}:${pad2(d.getMinutes())}:${pad2(d.getSeconds())}`;
});
</script>

<style scoped>
.clock { display: flex; flex-direction: column; align-items: flex-end; line-height: 1.15; color: var(--text-main); }
.date { font-size: 12px; color: var(--text-muted); }
.time { font-size: 16px; font-weight: 600; font-variant-numeric: tabular-nums; letter-spacing: 0.5px; color: var(--text-main); }
</style>
