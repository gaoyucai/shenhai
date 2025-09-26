<template>
  <div class="crumbs">
    <el-breadcrumb separator="/">
      <el-breadcrumb-item v-for="(c,i) in items" :key="i">{{ c }}</el-breadcrumb-item>
    </el-breadcrumb>
    <div class="title">{{ title }}</div>
  </div>
</template>

<script setup lang="ts">
import { computed } from 'vue';
import { useRoute } from 'vue-router';
const route = useRoute();
const title = computed(()=> (route.meta.title as string) || '');
const items = computed(()=> ['控制台', title.value].filter(Boolean));
</script>

<style scoped>
.crumbs{ display: flex; align-items: baseline; gap: 12px; margin: 8px 0 12px; }
.title{ font-size: 18px; font-weight: 700; }
</style>

