<template>
  <div class="we-editor">
    <Toolbar
      class="we-toolbar"
      :editor="editorRef"
      :defaultConfig="toolbarConfig"
    />
    <Editor
      class="we-content"
      v-model="valueHtml"
      :defaultConfig="editorConfig"
      @onCreated="handleCreated"
      @onChange="handleChange"
    />
  </div>
</template>

<script setup lang="ts">
import '@wangeditor/editor/dist/css/style.css'
import { shallowRef, ref, watch, onBeforeUnmount } from 'vue'
import { Editor, Toolbar } from '@wangeditor/editor-for-vue'

const props = defineProps<{ modelValue: string | undefined }>()
const emit = defineEmits(['update:modelValue'])

const editorRef = shallowRef<any>(null)
const valueHtml = ref(props.modelValue || '')

watch(
  () => props.modelValue,
  (val) => {
    const next = val || ''
    if (next !== valueHtml.value) {
      valueHtml.value = next
    }
  }
)

const toolbarConfig = {
  excludeKeys: ['fullScreen'],
}

const editorConfig = {
  placeholder: '请输入详细内容，可支持富文本格式',
}

function handleCreated(editor: any) {
  editorRef.value = editor
}

function handleChange() {
  emit('update:modelValue', valueHtml.value)
}

onBeforeUnmount(() => {
  const editor = editorRef.value
  if (editor) {
    editor.destroy()
    editorRef.value = null
  }
})
</script>

<style scoped>
.we-editor {
  border: 1px solid #dcdfe6;
  border-radius: 6px;
  overflow: hidden;
  display: flex;
  flex-direction: column;
}

.we-toolbar {
  border-bottom: 1px solid #e4e7ed;
}

.we-content {
  min-height: 220px;
}
</style>
