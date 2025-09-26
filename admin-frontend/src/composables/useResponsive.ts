import { onBeforeUnmount, onMounted, ref } from 'vue';

const hasWindow = typeof window !== 'undefined';

export function useResponsive(breakpoint = 1024) {
  const initialWidth = hasWindow ? window.innerWidth : breakpoint + 1;
  const width = ref(initialWidth);
  const isMobile = ref(initialWidth < breakpoint);

  const update = () => {
    if (!hasWindow) return;
    width.value = window.innerWidth;
    isMobile.value = window.innerWidth < breakpoint;
  };

  onMounted(() => {
    update();
    if (hasWindow) window.addEventListener('resize', update);
  });

  onBeforeUnmount(() => {
    if (hasWindow) window.removeEventListener('resize', update);
  });

  return { isMobile, width, update };
}
