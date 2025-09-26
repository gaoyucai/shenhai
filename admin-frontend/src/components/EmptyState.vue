<template>
  <div class="empty">
    <div class="icon">🗂️</div>
    <div class="title">{{ title || '暂无数据' }}</div>
    <div v-if="desc" class="desc">{{ desc }}</div>
    <slot />
  </div>
</template>

<script setup lang="ts">
defineProps<{ title?: string; desc?: string }>();
</script>

<style scoped>
.empty { padding: 24px; display: grid; place-items: center; gap: 8px; color: var(--text-muted); background: var(--bg-card); border: 1px dashed var(--border-subtle); border-radius: 10px; }
.icon { font-size: 28px; line-height: 1; }
.title { color: var(--text-main); font-weight: 600; }
.desc { font-size: 12px; }
</style>

