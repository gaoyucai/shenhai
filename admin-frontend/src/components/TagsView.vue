<template>
  <div class="tags">
    <el-tag
      v-for="t in tags"
      :key="t.path"
      :type="t.path === $route.path ? 'primary' : 'info'"
      effect="plain"
      closable
      @close="close(t)"
      @click="go(t)"
    >{{ t.title }}</el-tag>
  </div>
</template>

<script setup lang="ts">
import { useRoute, useRouter } from 'vue-router';
import { computed } from 'vue';

type Tag = { path: string; title: string };
const router = useRouter();
const tags = computed<Tag[]>(() => {
  const raw = localStorage.getItem('tagsView') || '[]';
  try{ return JSON.parse(raw); } catch { return []; }
});

function save(list: Tag[]){ localStorage.setItem('tagsView', JSON.stringify(list)); }
function go(t: Tag){ router.push(t.path); }
function close(t: Tag){
  const list = tags.value.filter(x => x.path !== t.path);
  save(list);
  if (t.path === router.currentRoute.value.path && list.length) router.push(list[list.length-1].path);
}
</script>

<style scoped>
.tags{ display: flex; gap: 8px; flex-wrap: wrap; margin: 6px 0 10px; }
</style>

