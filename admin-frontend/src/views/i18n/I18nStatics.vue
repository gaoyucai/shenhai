<template>
  <div>
    <div class="filter-bar">
      <div class="filter-group">
        <el-button type="primary" round size="small" @click="openEdit()">新增静态文案</el-button>
      </div>
      <div class="filter-group">
        <span class="filter-label">语言</span>
        <el-select v-model="lang" placeholder="全部" style="width: 140px" size="small" clearable>
          <el-option v-for="opt in langOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
        </el-select>
        <span class="filter-label">平台</span>
        <el-select v-model="platform" placeholder="全部" style="width: 140px" size="small" clearable>
          <el-option v-for="opt in platformOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
        </el-select>
        <span class="filter-label">上下文</span>
        <el-select v-model="context" placeholder="全部" style="width: 160px" size="small" clearable filterable allow-create>
          <el-option v-for="opt in contextOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
        </el-select>
        <el-button size="small" type="primary" plain round @click="load">筛选</el-button>
        <ColumnPicker :columns="columns" v-model="colArray" :defaults="defaultCols" />
      </div>
    </div>

    <div class="table-container table-sticky-header">
      <el-table :data="rows" v-loading="loading" size="small" height="520" stripe @header-dragend="onColDragEnd">
        <el-table-column v-if="show('translationKey')" column-key="translationKey" label="Key" :width="colW('translationKey', 200)" show-overflow-tooltip>
          <template #default="scope">{{ scope.row.translationKey }}</template>
        </el-table-column>
        <el-table-column v-if="show('displayName')" column-key="displayName" label="显示名称" :width="colW('displayName', 180)" show-overflow-tooltip>
          <template #default="scope">{{ scope.row.displayName || resolveKeyLabel(scope.row.translationKey) }}</template>
        </el-table-column>
        <el-table-column v-if="show('languageCode')" column-key="languageCode" label="语言" :width="colW('languageCode', 100)">
          <template #default="scope">{{ resolveLangLabel(scope.row.languageCode) }}</template>
        </el-table-column>
        <el-table-column v-if="show('platform')" column-key="platform" label="平台" :width="colW('platform', 110)">
          <template #default="scope">{{ resolvePlatformLabel(scope.row.platform) }}</template>
        </el-table-column>
        <el-table-column v-if="show('context')" column-key="context" label="上下文" :width="colW('context', 150)" show-overflow-tooltip prop="context" />
        <el-table-column v-if="show('translationValue')" column-key="translationValue" label="文案内容" :width="colW('translationValue', 260)" show-overflow-tooltip prop="translationValue" />
        <el-table-column v-if="show('isActive')" column-key="isActive" label="启用" :width="colW('isActive', 100)">
          <template #default="scope">
            <el-switch v-model="scope.row.isActive" @change="toggleActive(scope.row)" />
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220">
          <template #default="scope">
            <el-button link type="primary" size="small" @click="openEdit(scope.row)">编辑</el-button>
            <el-popconfirm title="确定删除该文案？" @confirm="remove(scope.row)">
              <template #reference>
                <el-button link type="danger" size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </el-table-column>
      </el-table>
    </div>

    <div class="pager">
      <el-pagination
        background
        layout="prev, pager, next, sizes, total"
        :total="total"
        :page-size="size"
        :current-page="page"
        @current-change="(p:number)=>{page=p; load();}"
        @size-change="(s:number)=>{size=s; load();}"
      />
    </div>

    <el-dialog v-model="visible" :title="form.id ? '编辑静态文案' : '新增静态文案'" width="820px">
      <el-form :model="form" label-width="120px" class="form-grid">
        <el-form-item label="Key">
          <el-select v-model="form.translationKey" placeholder="选择或输入 key" filterable allow-create default-first-option>
            <el-option v-for="opt in keyOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="显示名称">
          <el-input v-model="form.displayName" placeholder="例如：联系我们按钮" />
        </el-form-item>
        <el-form-item label="语言">
          <el-select v-model="form.languageCode" placeholder="选择语言">
            <el-option v-for="opt in langOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="平台">
          <el-select v-model="form.platform" placeholder="选择平台">
            <el-option v-for="opt in platformOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="上下文">
          <el-select v-model="form.context" placeholder="选择上下文" filterable allow-create default-first-option>
            <el-option v-for="opt in contextOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="文案内容">
          <el-input v-model="form.translationValue" type="textarea" :rows="5" maxlength="1000" show-word-limit />
        </el-form-item>
        <el-form-item label="启用">
          <el-switch v-model="form.isActive" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible = false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, watch } from 'vue'
import http from '../../api/http'
import ColumnPicker from '../../components/ColumnPicker.vue'

const rows = ref<any[]>([])
const loading = ref(false)
const page = ref(1)
const size = ref(10)
const total = ref(0)
const lang = ref<string>('')
const platform = ref<string>('')
const context = ref<string>('')

const langOptions = [
  { value: 'zh', label: '中文' },
  { value: 'en', label: '英文' },
  { value: 'ja', label: '日文' },
  { value: 'de', label: '德文' }
]

const platformOptions = [
  { value: 'website', label: '官网' },
  { value: 'admin', label: '后台' },
  { value: 'app', label: '移动端' }
]

const contextOptions = [
  { value: 'header', label: '页头' },
  { value: 'footer', label: '页脚' },
  { value: 'home', label: '首页' },
  { value: 'product', label: '产品' },
  { value: 'contact', label: '联系我们' },
  { value: 'quote', label: '询盘页面' }
]

const keyOptions = [
  { value: 'header.cta.contact', label: '页头-联系我们按钮' },
  { value: 'footer.contact.phone', label: '页脚-联系电话' },
  { value: 'footer.contact.address', label: '页脚-联系地址' },
  { value: 'contact.form.title', label: '联系表单标题' },
  { value: 'contact.form.subtitle', label: '联系表单副标题' },
  { value: 'contact.info.address', label: '联系我们-地址' },
  { value: 'contact.info.phone', label: '联系我们-电话' },
  { value: 'contact.info.email', label: '联系我们-邮箱' },
  { value: 'contact.info.hours', label: '联系我们-工作时间' }
]

async function load(){
  loading.value = true
  try {
    const { data } = await http.get('/admin/i18n/statics', {
      params: {
        page: page.value,
        size: size.value,
        lang: lang.value || undefined,
        platform: platform.value || undefined,
        context: context.value || undefined
      }
    })
    rows.value = data.data.content
    total.value = data.data.totalElements
  } finally {
    loading.value = false
  }
}

onMounted(load)

const visible = ref(false)
const submitting = ref(false)
const form = reactive<any>({
  id: null,
  translationKey: '',
  displayName: '',
  languageCode: 'zh',
  platform: 'website',
  context: '',
  translationValue: '',
  isActive: true
})

function defaultForm(){
  Object.assign(form, {
    id: null,
    translationKey: '',
    displayName: '',
    languageCode: lang.value || 'zh',
    platform: platform.value || 'website',
    context: context.value || '',
    translationValue: '',
    isActive: true
  })
}

function openEdit(row?: any){
  if (row) {
    Object.assign(form, {
      id: row.id,
      translationKey: row.translationKey,
      displayName: row.displayName || resolveKeyLabel(row.translationKey),
      languageCode: row.languageCode || 'zh',
      platform: row.platform || 'website',
      context: row.context || '',
      translationValue: row.translationValue,
      isActive: row.isActive !== undefined ? row.isActive : true
    })
  } else {
    defaultForm()
  }
  visible.value = true
}

function resolveKeyLabel(key: string){
  if (!key) return ''
  const hit = keyOptions.find(opt => opt.value === key)
  return hit ? hit.label : key
}

function resolveLangLabel(code: string){
  const hit = langOptions.find(opt => opt.value === code)
  return hit ? hit.label : code
}

function resolvePlatformLabel(code: string){
  if (!code) return '官网'
  const hit = platformOptions.find(opt => opt.value === code)
  return hit ? hit.label : code
}

async function save(){
  submitting.value = true
  try {
    const payload = { ...form }
    if (!payload.displayName || payload.displayName.trim() === '') {
      payload.displayName = resolveKeyLabel(payload.translationKey)
    }
    if (payload.id) {
      await http.put(`/admin/i18n/statics/${payload.id}`, payload)
    } else {
      await http.post('/admin/i18n/statics', payload)
    }
    visible.value = false
    load()
  } finally {
    submitting.value = false
  }
}

async function remove(row: any){
  await http.delete(`/admin/i18n/statics/${row.id}`)
  load()
}

async function toggleActive(row: any){
  try {
    await http.put(`/admin/i18n/statics/${row.id}`, { ...row })
  } catch (e:any) {
    row.isActive = !row.isActive
    (window as any).ElMessage && (window as any).ElMessage.error(e?.response?.data?.message || '更新失败')
  }
}

const defaultCols = ['translationKey','displayName','languageCode','platform','context','translationValue','isActive']
const columns = [
  { prop: 'translationKey', label: 'Key' },
  { prop: 'displayName', label: '显示名称' },
  { prop: 'languageCode', label: '语言' },
  { prop: 'platform', label: '平台' },
  { prop: 'context', label: '上下文' },
  { prop: 'translationValue', label: '文案内容' },
  { prop: 'isActive', label: '启用' }
]

const visibleCols = ref<string[]>((localStorage.getItem('table:i18n-statics:cols') || defaultCols.join(',')).split(',').filter(Boolean))
const colArray = computed<string[]>({
  get(){ return visibleCols.value },
  set(v: string[]){ visibleCols.value = v }
})
watch(visibleCols, v => localStorage.setItem('table:i18n-statics:cols', v.join(',')), { deep: true })

const COLW_KEY = 'table:colwidths:i18n-statics'
const colWidths = ref<Record<string, number>>(JSON.parse(localStorage.getItem(COLW_KEY) || '{}'))
function show(prop: string){ return visibleCols.value.includes(prop) }
function colW(key: string, d?: number){ return colWidths.value[key] || d }
function onColDragEnd(newWidth: number, oldWidth: number, column: any){
  const key = column?.columnKey || column?.property
  if (!key) return
  colWidths.value = { ...colWidths.value, [key]: newWidth }
  localStorage.setItem(COLW_KEY, JSON.stringify(colWidths.value))
}
</script>

<style scoped>
.filter-bar { margin-bottom: 12px; display: flex; flex-wrap: wrap; gap: 12px; }
.filter-group { display: flex; align-items: center; gap: 8px; flex-wrap: wrap; }
.filter-label { color: #64748b; font-size: 12px; }
.pager { margin-top: 12px; display: flex; justify-content: flex-end; }
.form-grid :deep(.el-form-item) { margin-right: 12px; }
</style>
