<template>
  <svg :width="width" :height="height" viewBox="0 0 100 30" class="mini-chart">
    <polyline
      :points="points"
      fill="none"
      stroke="#409EFF"
      stroke-width="2"
      stroke-linejoin="round"
      stroke-linecap="round"
    />
    <template v-if="showArea">
      <polyline :points="areaPoints" fill="rgba(64,158,255,0.15)" stroke="none" />
    </template>
  </svg>
  <div v-if="label" class="label">{{ label }}</div>
  <div v-if="subtitle" class="subtitle">{{ subtitle }}</div>
</template>

<script setup lang="ts">
import { computed } from 'vue';

const props = defineProps<{
  data: number[];
  width?: number;
  height?: number;
  showArea?: boolean;
  label?: string;
  subtitle?: string;
}>();

const width = props.width ?? 220;
const height = props.height ?? 60;

const points = computed(() => {
  const arr = props.data && props.data.length ? props.data : [0];
  const max = Math.max(...arr);
  const min = Math.min(...arr);
  const rng = (max === min) ? (max || 1) : (max - min);
  const n = Math.max(1, arr.length - 1);
  return arr.map((v, i) => {
    const x = (i / n) * 100;
    const y = 28 - ((v - min) / rng) * 26; // padding top/bottom
    return `${x.toFixed(2)},${y.toFixed(2)}`;
  }).join(' ');
});

const areaPoints = computed(() => {
  if (!props.data || !props.data.length) return '';
  const base = points.value;
  return `0,30 ${base} 100,30`;
});
</script>

<style scoped>
.mini-chart { display: block; }
.label { font-size: 12px; color: #666; margin-top: 4px; }
.subtitle { font-size: 12px; color: #999; }
</style>

