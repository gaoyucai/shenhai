<template>
  <div>
    <div class="filter-bar">
      <div class="filter-group">
        <el-button type="primary" @click="openEdit()" round size="small">新建方案</el-button>
        <el-button :disabled="!selected.ids().length" @click="()=>batchSetActive(true)" size="small">批量启用</el-button>
        <el-button :disabled="!selected.ids().length" @click="()=>batchSetActive(false)" size="small">批量禁用</el-button>
        <el-button @click="exportExcel" size="small">导出 Excel</el-button>
        <el-button text size="small" :disabled="!selected.ids().length" @click="selected.clear()">清空已选({{ selected.ids().length }})</el-button>
      </div>
      <div class="filter-group">
        <el-input v-model="q" size="small" placeholder="搜索名称/标识" style="width:200px" clearable @keyup.enter.native="onFilterChange" @clear="onFilterChange" />
        <el-select v-model="activeFilter" placeholder="启用状态" size="small" clearable style="width: 120px" @change="onFilterChange">
          <el-option label="启用" :value="true" />
          <el-option label="禁用" :value="false" />
        </el-select>
        <span class="filter-label">显示</span>
        <el-switch v-model="showTrash" active-text="回收站" />
      </div>
    </div>
    <div class="table-container table-sticky-header">
    <el-table ref="tableRef" :data="rows" style="width: 100%" size="small" height="520" v-loading="loading" stripe row-key="id" :reserve-selection="true" @selection-change="onSel">
      <el-table-column type="selection" width="48" />
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="slug" label="标识" />
      <el-table-column prop="sort_order" label="排序" width="80" />
      <el-table-column label="操作" width="300">
        <template #default="scope">
          <template v-if="!showTrash">
            <el-button link type="primary" size="small" @click="openEdit(scope.row)">编辑</el-button>
            <el-button link type="primary" size="small" @click="openLink(scope.row)">关联产品</el-button>
            <el-popconfirm title="确定删除？" @confirm="remove(scope.row)">
              <template #reference>
                <el-button link type="danger" size="small">删除</el-button>
              </template>
            </el-popconfirm>
          </template>
          <template v-else>
            <el-button link type="primary" size="small" @click="restore(scope.row)">恢复</el-button>
            <el-popconfirm title="彻底删除后不可恢复，确定？" @confirm="purge(scope.row)">
              <template #reference>
                <el-button link type="danger" size="small">彻底删除</el-button>
              </template>
            </el-popconfirm>
          </template>
        </template>
      </el-table-column>
    </el-table>
    </div>

    <div class="pager">
      <el-pagination background layout="prev, pager, next, sizes, total"
        :total="total" :page-size="size" :current-page="page"
        @current-change="p=>{page=p; load()}" @size-change="s=>{size=s; load()}" />
    </div>

    <el-dialog v-model="visible" :title="form.id? '编辑方案':'新建方案'" width="900px">
      <el-form label-width="110px" :model="form" class="solution-form">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="标识"><el-input v-model="form.slug" /></el-form-item>
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="副标题"><el-input v-model="form.subtitle" /></el-form-item>
        <el-form-item label="封面图">
          <div class="cover-uploader">
            <UploadImage v-model="form.image_url" :enableCrop="true" :crop-aspect="1.8" placeholder="上传封面图" />
            <small class="form-hint">建议尺寸≥ 1200×600，支持 JPG/PNG/WebP</small>
          </div>
        </el-form-item>
        <el-form-item label="图集">
          <div class="gallery-container">
            <div v-for="(img, idx) in form.gallery" :key="idx" class="gallery-item">
              <UploadImage v-model="form.gallery[idx]" />
              <div class="gallery-actions">
                <el-input size="small" v-model="form.gallery[idx]" placeholder="图片地址" />
                <el-button text type="danger" size="small" @click="removeGallery(idx)">移除</el-button>
              </div>
            </div>
            <el-button type="primary" link size="small" @click="addGallery">新增图片</el-button>
          </div>
        </el-form-item>
        <el-form-item label="附件文档">
          <div class="doc-container">
            <div v-for="(doc, idx) in form.documents" :key="idx" class="doc-item">
              <div class="doc-fields">
                <el-input v-model="doc.title" placeholder="显示名称" size="small" />
                <el-input v-model="doc.url" placeholder="文件链接" size="small" />
              </div>
              <div class="doc-meta">
                <span v-if="doc.filename" class="doc-meta-text">{{ doc.filename }} <span v-if="doc.size">({{ formatSize(doc.size) }})</span></span>
                <el-button link type="primary" size="small" @click="openInNewTab(doc.url)" :disabled="!doc.url">预览</el-button>
                <el-button link type="danger" size="small" @click="removeDoc(idx)">删除</el-button>
              </div>
            </div>
            <div class="doc-actions">
              <input ref="docFileInput" type="file" style="display:none" @change="onDocFileChange" />
              <el-button size="small" @click="triggerDocUpload">上传文件</el-button>
              <el-button size="small" text @click="addDocManual">添加外链</el-button>
            </div>
          </div>
        </el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort_order" :min="0" /></el-form-item>
        <el-form-item label="启用"><el-switch v-model="form.is_active" /></el-form-item>
      </el-form>

      <el-divider>多语言内容</el-divider>
      <el-tabs v-model="i18nLang" type="border-card">
        <el-tab-pane name="zh">
          <template #label>
            <span>中文(zh)</span>
            <span v-if="i18nCoverage.zh" class="i18n-dot" />
          </template>
        </el-tab-pane>
        <el-tab-pane name="en">
          <template #label>
            <span>English(en)</span>
            <span v-if="i18nCoverage.en" class="i18n-dot" />
          </template>
        </el-tab-pane>
        <el-tab-pane name="ja">
          <template #label>
            <span>日本語(ja)</span>
            <span v-if="i18nCoverage.ja" class="i18n-dot" />
          </template>
        </el-tab-pane>
        <el-tab-pane name="de">
          <template #label>
            <span>Deutsch(de)</span>
            <span v-if="i18nCoverage.de" class="i18n-dot" />
          </template>
        </el-tab-pane>
      </el-tabs>
      <div class="i18n-wrapper">
        <el-form :model="i18nForm" label-width="110px">
          <el-form-item label="名称"><el-input v-model="i18nForm.name" placeholder="当前语言名称" /></el-form-item>
          <el-form-item label="标题"><el-input v-model="i18nForm.title" placeholder="当前语言标题" /></el-form-item>
          <el-form-item label="副标题"><el-input v-model="i18nForm.subtitle" placeholder="当前语言副标题" /></el-form-item>
          <el-form-item label="描述"><el-input v-model="i18nForm.description" type="textarea" placeholder="当前语言描述" /></el-form-item>
          <el-form-item label="详细内容">
            <div class="i18n-editor">
              <div class="i18n-editor-toolbar">
                <el-button size="small" @click="i18nForm.detailed_content = ''">清空</el-button>
              </div>
              <QuillEditor v-if="visible && quillReady" v-model:content="i18nForm.detailed_content" :toolbar="quillToolbar" content-type="html" theme="snow" style="height: 220px" />
              <div class="editor-metric">字符：{{ i18nDetailChars }}</div>
            </div>
          </el-form-item>
          <el-form-item label="SEO 标题"><el-input v-model="i18nForm.seo_title" placeholder="当前语言 SEO 标题" /></el-form-item>
          <el-form-item label="SEO 描述"><el-input v-model="i18nForm.seo_description" type="textarea" placeholder="当前语言 SEO 描述" /></el-form-item>
          <el-form-item label="附件">
            <div class="i18n-documents">
              <div v-if="i18nForm.documents?.length" class="doc-list">
                <div v-for="(doc, idx) in i18nForm.documents" :key="idx" class="doc-item">
                  <div class="doc-head">
                    <el-input v-model="doc.title" size="small" placeholder="附件标题" />
                    <el-button text type="danger" size="small" @click="removeI18nDocument(idx)">删除</el-button>
                  </div>
                  <div class="doc-meta">
                    <a :href="ensureAbsolute(doc.url)" target="_blank">{{ doc.filename || '查看附件' }}</a>
                    <span v-if="formatSize(doc.size)" class="doc-size">{{ formatSize(doc.size) }}</span>
                    <span v-if="doc.mimeType" class="doc-mime">{{ doc.mimeType }}</span>
                  </div>
                </div>
              </div>
              <div v-else class="doc-empty">暂无附件</div>
              <el-upload
                ref="i18nDocUploader"
                class="doc-upload"
                :show-file-list="false"
                :http-request="onI18nDocRequest"
                accept=".pdf,.doc,.docx,.ppt,.pptx,.xls,.xlsx">
                <el-button size="small" :loading="i18nDocUploading">上传附件</el-button>
              </el-upload>
              <el-progress
                v-if="i18nDocUploading"
                class="doc-progress"
                :percentage="i18nDocProgress"
                :stroke-width="4"
                :show-text="i18nDocProgress === 100"
              />
            </div>
          </el-form-item>
        </el-form>
      </div>

      <template #footer>
        <el-button @click="visible=false">取消</el-button>
        <el-button @click="saveI18n" :loading="savingI18n" :disabled="!form.id">保存当前语言</el-button>
        <el-button type="primary" @click="save" :loading="submitting">保存基础信息</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="linkVisible" title="关联产品" width="520px">
      <el-select v-model="linkProductIds" multiple filterable placeholder="选择产品（按选择顺序保存）" style="width: 100%;">
        <el-option v-for="p in productOptions" :key="p.id" :label="p.name" :value="p.id" />
      </el-select>
      <template #footer>
        <el-button @click="linkVisible=false">取消</el-button>
        <el-button type="primary" @click="saveLink" :loading="submitting">保存</el-button>
  </template>
</el-dialog>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, watch, nextTick, computed, defineAsyncComponent } from 'vue';
import { useRoute } from 'vue-router';
import http from '../../api/http';
import * as XLSX from 'xlsx/xlsx.mjs';
import { useCrossPageSelection } from '../../composables/useCrossPageSelection';
import UploadImage from '../../components/UploadImage.vue';
import { resolveAssetUrl } from '../../utils/backend';

const QuillEditor = defineAsyncComponent(async () => {
  await ensureQuillReady();
  const mod: any = await import('@vueup/vue-quill');
  return mod.QuillEditor;
});

const rows = ref<any[]>([]);
const loading = ref(false);
const page = ref(1); const size = ref(10); const total = ref(0);
const showTrash = ref(localStorage.getItem('solutions:trash')==='true');
const selected = useCrossPageSelection('table:solutions:selectedIds');
const tableRef = ref();
function onSel(list:any[]){
  const idsOnPage = rows.value.map(r=>r.id);
  idsOnPage.forEach((id:number)=> selected.toggle(id, false));
  list.forEach((r:any)=> selected.toggle(r.id, true));
}

const q = ref<string>(localStorage.getItem('solutions:q') || '');
const activeFilter = ref<boolean | undefined>(localStorage.getItem('solutions:active') ? localStorage.getItem('solutions:active')==='true' : undefined);
function persistFilters(){ localStorage.setItem('solutions:q', q.value||''); localStorage.setItem('solutions:active', String(activeFilter.value==null? '': activeFilter.value)); localStorage.setItem('solutions:trash', String(showTrash.value)); }
function onFilterChange(){ page.value=1; persistFilters(); load(); }

async function load(){
  loading.value = true;
  try {
    const url = showTrash.value ? '/admin/solutions/trash' : '/admin/solutions';
    const params:any = { page: page.value, size: size.value };
    if (!showTrash.value){ if (q.value) params.q = q.value; if (activeFilter.value!=null && activeFilter.value!==undefined) params.active = activeFilter.value; }
    const { data } = await http.get(url, { params });
    rows.value = data.data.content; total.value = data.data.totalElements;
    await nextTick(); selected.syncTableSelection(tableRef.value, rows.value, 'id');
  } catch (e: any) {
    (window as any).ElMessage && (window as any).ElMessage.error(e?.response?.data?.message || '加载方案数据失败');
  } finally { loading.value = false; }
}
const route = useRoute();
onMounted(()=>{
  load();
  const lastLang = localStorage.getItem('solutions:i18n:lang') as any;
  if (lastLang) i18nLang.value = lastLang;
  if (route.query.create) openEdit();
});
watch(showTrash, ()=>{ page.value=1; onFilterChange(); });

const visible = ref(false);
const submitting = ref(false);
const form = reactive<any>({
  id: null,
  name: '',
  slug: '',
  title: '',
  subtitle: '',
  description: '',
  detailed_content: '',
  image_url: '',
  gallery: [] as string[],
  documents: [] as any[],
  features: [] as string[],
  applications: [] as string[],
  key_benefits: [] as string[],
  target_industries: [] as string[],
  sort_order: 0,
  is_active: true
});

const quillReady = ref(false);
const i18nLang = ref<'zh'|'en'|'ja'|'de'>('zh');
const createI18nDefaults = () => ({
  name: '',
  title: '',
  subtitle: '',
  description: '',
  detailed_content: '',
  seo_title: '',
  seo_description: '',
  documents: [] as any[]
});
const i18nForm = reactive<any>(createI18nDefaults());
const i18nCoverage = reactive<Record<'zh'|'en'|'ja'|'de', boolean>>({ zh: false, en: false, ja: false, de: false });
const savingI18n = ref(false);
const i18nDocUploader = ref<any>(null);
const i18nDocUploading = ref(false);
const i18nDocProgress = ref(0);
type FileValidationResult = { ok: boolean; message?: string };

type UploadRequestOptions = {
  file: File | { raw: File };
  onProgress?: (evt: { percent: number }) => void;
  onSuccess?: (response: any, file: File) => void;
  onError?: (err: any) => void;
};
const allowedI18nDocExt = ['pdf', 'doc', 'docx', 'ppt', 'pptx', 'xls', 'xlsx'];
const allowedI18nDocMime = [
  'application/pdf',
  'application/msword',
  'application/vnd.openxmlformats-officedocument.wordprocessingml.document',
  'application/vnd.ms-powerpoint',
  'application/vnd.openxmlformats-officedocument.presentationml.presentation',
  'application/vnd.ms-excel',
  'application/vnd.openxmlformats-officedocument.spreadsheetml.sheet'
];
const maxI18nDocSize = Infinity;
const i18nDirty = ref(false);
let i18nTimer:any = null;
let skipI18nWatch = false;
function normalizeArray<T>(value: T[] | null | undefined, clone = true): T[]{
  if (!Array.isArray(value)) return [];
  return clone ? value.map(v => (typeof v === 'object' ? { ...(v as any) } : v)) as T[] : value;
}

async function openEdit(row?: any){
  const base = {
    id: null,
    name: '',
    slug: '',
    title: '',
    subtitle: '',
    description: '',
    detailed_content: '',
    image_url: '',
    gallery: [] as string[],
    documents: [] as any[],
    features: [] as string[],
    applications: [] as string[],
    key_benefits: [] as string[],
    target_industries: [] as string[],
    sort_order: 0,
    is_active: true
  };
  if (row) {
    Object.assign(base, row, {
      gallery: normalizeArray<string>(row.gallery),
      documents: normalizeArray<any>(row.documents),
      features: normalizeArray<string>(row.features, false),
      applications: normalizeArray<string>(row.applications, false),
      key_benefits: normalizeArray<string>(row.key_benefits, false),
      target_industries: normalizeArray<string>(row.target_industries, false)
    });
  }
  Object.assign(form, base);
  const lastLang = localStorage.getItem('solutions:i18n:lang') as any;
  skipI18nWatch = true;
  i18nLang.value = lastLang || 'zh';
  Object.assign(i18nForm, createI18nDefaults());
  i18nDirty.value = false;
  await nextTick();
  skipI18nWatch = false;
  await ensureQuillReady();
  visible.value = true;
  if (base.id) {
    await loadI18n(i18nLang.value);
  }
}

watch(()=>[
  i18nForm.name,
  i18nForm.title,
  i18nForm.subtitle,
  i18nForm.description,
  i18nForm.detailed_content,
  Array.isArray(i18nForm.documents) ? i18nForm.documents.length : 0
], () => {
  i18nCoverage[i18nLang.value] = !!(
    i18nForm.name ||
    i18nForm.title ||
    i18nForm.subtitle ||
    i18nForm.description ||
    i18nForm.detailed_content ||
    (Array.isArray(i18nForm.documents) && i18nForm.documents.length)
  );
}, { deep: true });

watch(i18nLang, (v) => localStorage.setItem('solutions:i18n:lang', v));
watch(() => i18nLang.value, async (lang) => {
  if (!form.id || skipI18nWatch) return;
  await loadI18n(lang);
});

const i18nDetailChars = computed(() => (i18nForm.detailed_content || '').replace(/<[^>]+>/g, '').length);


async function save(){
  submitting.value = true;
  try {
    const payload = JSON.parse(JSON.stringify(form));
    if (form.id) await http.put(`/admin/solutions/${form.id}`, payload);
    else await http.post('/admin/solutions', payload);
    visible.value = false; load();
  } finally { submitting.value = false; }
}

function addGallery(){
  form.gallery.push('');
}
function removeGallery(idx:number){
  form.gallery.splice(idx,1);
}

const docFileInput = ref<HTMLInputElement|null>(null);
function triggerDocUpload(){
  docFileInput.value?.click();
}
function addDocManual(){
  form.documents.push({ title: '', url: '', filename: '', size: null, mimeType: '' });
}
function removeDoc(idx:number){
  form.documents.splice(idx,1);
}
function openInNewTab(url?: string){
  if (!url) return;
  window.open(url, '_blank');
}
function formatSize(size?: number | null){
  if (!size || size <= 0) return '';
  if (size < 1024) return `${size}B`;
  if (size < 1024 * 1024) return `${(size / 1024).toFixed(1)}KB`;
  return `${(size / 1024 / 1024).toFixed(1)}MB`;
}
async function onDocFileChange(e: Event){
  const input = e.target as HTMLInputElement;
  const file = (input.files && input.files[0]) || null;
  if (!file) return;
  try {
    const fd = new FormData();
    fd.append('file', file);
    fd.append('type', 'document');
    const { data } = await http.post('/upload', fd, { headers: { 'Content-Type': 'multipart/form-data' } });
    const info = data?.data || {};
    form.documents.push({
      title: file.name.replace(/\.[^.]+$/,''),
      url: info.url || '',
      filename: info.filename || file.name,
      size: info.size || file.size,
      mimeType: file.type
    });
  } catch (err: any) {
    (window as any).ElMessage && (window as any).ElMessage.error(err?.response?.data?.message || '附件上传失败');
  } finally {
    if (input) input.value = '';
  }
}

async function remove(row: any){
  await http.delete(`/admin/solutions/${row.id}`);
  load();
}

watch(i18nForm, () => {
  if (!form.id || skipI18nWatch) return;
  i18nDirty.value = true;
  if (i18nTimer) clearTimeout(i18nTimer);
  i18nTimer = setTimeout(() => { saveI18n(); }, 1500);
}, { deep: true });

async function ensureQuillReady(){
  try {
    if ((window as any).Quill) {
      quillReady.value = true;
      return;
    }
    const mod:any = await import('quill');
    const Q:any = mod?.default || mod;
    (window as any).Quill = Q;
    quillReady.value = true;
  } catch (e) {
    quillReady.value = false;
  }
}

const quillToolbar = {
  container: [
    ['bold', 'italic', 'underline', 'strike'],
    [{ header: 1 }, { header: 2 }],
    [{ list: 'ordered' }, { list: 'bullet' }],
    [{ indent: '-1' }, { indent: '+1' }],
    [{ size: ['small', false, 'large', 'huge'] }],
    [{ color: [] }, { background: [] }],
    [{ align: [] }],
    ['link', 'image'],
    ['clean']
  ],
  handlers: {
    image: async function(this: any) {
      const input = document.createElement('input');
      input.type = 'file';
      input.accept = 'image/*';
      input.onchange = async () => {
        const file = (input.files && input.files[0]) || null;
        if (!file) return;
        try {
          const fd = new FormData();
          fd.append('file', file);
          fd.append('type', 'image');
          const { data } = await http.post('/upload', fd);
          const url = data?.data?.url || data?.data?.filename || '';
          if (!url) return;
          const quill = (this as any).quill;
          const range = quill.getSelection(true);
          const absolute = ensureAbsolute(url);
          quill.insertEmbed(range.index, 'image', absolute);
          quill.setSelection(range.index + 1, 0);
        } catch (e) {
          try { (window as any).ElMessage && (window as any).ElMessage.error('图片上传失败'); } catch {}
        }
      };
      input.click();
    }
  }
};

function normalizeI18nDoc(input: any){
  if (!input) return null;
  const url = input.url || input.filename || '';
  if (!url) return null;
  const rawSize = typeof input.size === 'number' ? input.size : Number(input.size ?? 0);
  const size = Number.isFinite(rawSize) && rawSize > 0 ? rawSize : undefined;
  return {
    title: input.title || '',
    url,
    filename: input.filename || '',
    size,
    mimeType: input.mimeType || ''
  };
}

async function loadI18n(lang: string){
  if (!form.id) return;
  skipI18nWatch = true;
  try {
    const { data } = await http.get(`/admin/solutions/${form.id}/i18n`, { params: { lang } });
    const payload = data?.data || {};
    const docs = Array.isArray(payload.documents) ? payload.documents.map(normalizeI18nDoc).filter(Boolean) : [];
    Object.assign(i18nForm, createI18nDefaults(), payload, { documents: docs });
    i18nDirty.value = false;
  } catch (e) {
    Object.assign(i18nForm, createI18nDefaults());
    i18nDirty.value = false;
  } finally {
    await nextTick();
    skipI18nWatch = false;
  }
}

function buildI18nPayload(){
  const docs = Array.isArray(i18nForm.documents) ? i18nForm.documents.map((doc:any) => normalizeI18nDoc(doc)).filter(Boolean) : [];
  return {
    name: i18nForm.name || '',
    title: i18nForm.title || '',
    subtitle: i18nForm.subtitle || '',
    description: i18nForm.description || '',
    detailed_content: i18nForm.detailed_content || '',
    seo_title: i18nForm.seo_title || '',
    seo_description: i18nForm.seo_description || '',
    documents: docs
  };
}

async function saveI18n(){
  if (!form.id) return;
  const payload = buildI18nPayload();
  savingI18n.value = true;
  try {
    await http.put(`/admin/solutions/${form.id}/i18n`, payload, { params: { lang: i18nLang.value } });
    (window as any).ElMessage && (window as any).ElMessage.success('当前语言已保存');
    i18nDirty.value = false;
  } finally {
    savingI18n.value = false;
  }
}

function extractFileExt(name?: string){
  if (!name) return '';
  const parts = name.split('.');
  const ext = parts.length > 1 ? parts.pop() || '' : '';
  return ext.toLowerCase().trim();
}

function validateI18nDoc(file: File): FileValidationResult {
  if (file.size > 50 * 1024 * 1024){
    const warn = '文件较大，上传可能耗时较久，请耐心等待。';
    try { (window as any).ElMessage && (window as any).ElMessage.warning(warn); } catch {}
  }
  const ext = extractFileExt(file.name);
  const mime = (file as any).type || '';
  const isExtAllowed = ext ? allowedI18nDocExt.includes(ext) : false;
  const isMimeAllowed = mime ? allowedI18nDocMime.includes(mime) : false;
  if (!isExtAllowed && !isMimeAllowed){
    const warn = `检测到非常规格式（扩展名：${ext || '无'}，MIME：${mime || '未知'}），将尝试上传，最终以服务器校验为准。`;
    try { (window as any).ElMessage && (window as any).ElMessage.warning(warn); } catch {}
    return { ok: true };
  }
  return { ok: true };
}

async function handleI18nDocUpload(file: File, uploadOptions?: UploadRequestOptions){
  i18nDocUploading.value = true;
  i18nDocProgress.value = 0;
  try {
    const fd = new FormData();
    fd.append('file', file);
    const { data } = await http.post('/upload', fd, {
      onUploadProgress(e){
        if (e?.total){
          const percent = Math.min(99, Math.round(e.loaded * 100 / e.total));
          i18nDocProgress.value = percent;
          uploadOptions?.onProgress?.({ percent });
        }
      }
    });
    const payload = data?.data || {};
    const url = payload.url || payload.filename || '';
    if (!url) throw new Error('附件上传失败');
    const doc = {
      title: file.name.replace(/\.[^.]+$/, ''),
      url,
      filename: payload.filename || file.name,
      size: payload.size ?? file.size,
      mimeType: payload.mimeType || file.type || ''
    };
    if (!Array.isArray(i18nForm.documents)) i18nForm.documents = [];
    i18nForm.documents.push(doc);
    i18nDocProgress.value = 100;
    uploadOptions?.onProgress?.({ percent: 100 });
    try { (window as any).ElMessage && (window as any).ElMessage.success('附件上传成功'); } catch {}
    uploadOptions?.onSuccess?.(payload, file);
  } catch (e: any) {
    try { (window as any).ElMessage && (window as any).ElMessage.error(e?.response?.data?.message || e?.message || '附件上传失败'); } catch {}
    uploadOptions?.onError?.(e);
  } finally {
    i18nDocUploading.value = false;
    setTimeout(() => { i18nDocProgress.value = 0; }, 800);
    try { i18nDocUploader.value?.clearFiles(); } catch {}
  }
}

async function onI18nDocRequest(options: UploadRequestOptions){
  const raw = (options.file as any)?.raw instanceof File ? (options.file as any).raw : options.file;
  if (!(raw instanceof File)){
    options.onError?.(new Error('文件格式异常'));
    try { i18nDocUploader.value?.clearFiles(); } catch {}
    return;
  }
  const validation = validateI18nDoc(raw);
  if (!validation.ok){
    options.onError?.(new Error(validation.message || '文件检测未通过'));
    try { i18nDocUploader.value?.clearFiles(); } catch {}
    return;
  }
  await handleI18nDocUpload(raw, options);
}

function removeI18nDocument(idx: number){
  if (!Array.isArray(i18nForm.documents)) return;
  i18nForm.documents.splice(idx, 1);
}

function ensureAbsolute(url?: string){
  return resolveAssetUrl(url) as any;
}

const linkVisible = ref(false);
const linkProductIds = ref<number[]>([]);
const productOptions = ref<any[]>([]);
let currentSolutionId: number | null = null;

async function openLink(row: any){
  currentSolutionId = row.id;
  linkProductIds.value = [];
  linkVisible.value = true;
  await Promise.all([loadProducts(), loadLinkedProducts(row.id)]);
}

async function loadProducts(){
  // 使用后台管理产品分页接口取前 100 条作为选项（可按需改为搜索）
  const { data } = await http.get('/admin/products', { params: { page: 1, size: 100 } });
  productOptions.value = data.data.content || [];
}

async function loadLinkedProducts(solutionId:number){
  try {
    const { data } = await http.get(`/admin/solutions/${solutionId}/products`);
    linkProductIds.value = Array.isArray(data.data) ? data.data : [];
  } catch (err:any) {
    linkProductIds.value = [];
  }
}

async function saveLink(){
  if (!currentSolutionId) return;
  submitting.value = true;
  try {
    await http.put(`/admin/solutions/${currentSolutionId}/products`, linkProductIds.value);
    linkVisible.value = false;
    (window as any).ElMessage && (window as any).ElMessage.success('关联产品已更新');
  } finally { submitting.value = false; }
}

function exportExcel(){
  const data = [['ID','名称','标识','标题','副标题','排序','启用'], ...rows.value.map(r=>[r.id,r.name,r.slug,r.title,r.subtitle,r.sort_order,r.is_active?'是':'否'])];
  const ws = XLSX.utils.aoa_to_sheet(data);
  const wb = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(wb, ws, '方案');
  XLSX.writeFile(wb, 'solutions.xlsx');
}

async function restore(row:any){ await http.put(`/admin/solutions/${row.id}/restore`); load(); }
async function purge(row:any){ await http.delete(`/admin/solutions/${row.id}/purge`); load(); }
async function batchSetActive(active:boolean){ const ids = selected.ids(); await http.put('/admin/solutions/batch/status', ids, { params: { active } }); selected.clear(); load(); }
</script>

<style scoped>
.toolbar { margin-bottom: 12px; }
.pager { margin-top: 12px; display: flex; justify-content: flex-end; }
.solution-form .gallery-container { display: flex; flex-direction: column; gap: 12px; }
.solution-form .gallery-item { display: flex; gap: 12px; align-items: flex-start; }
.solution-form .gallery-actions { display: flex; flex-direction: column; gap: 6px; flex: 1; }
.solution-form .gallery-actions .el-input { width: 100%; }
.cover-uploader { display: flex; flex-direction: column; gap: 6px; }
.form-hint { color: #909399; font-size: 12px; }
.doc-container { display: flex; flex-direction: column; gap: 12px; }
.doc-item { border: 1px solid #ebeef5; padding: 12px; border-radius: 6px; display: flex; flex-direction: column; gap: 8px; }
.doc-fields { display: flex; gap: 12px; }
.doc-fields .el-input { flex: 1; }
.doc-meta { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; color: #909399; }
.doc-meta-text { font-size: 13px; }
.doc-actions { display: flex; gap: 12px; }
.doc-actions .el-button + .el-button { margin-left: 0; }
.detail-editor { border: 1px solid #dcdfe6; border-radius: 6px; min-height: 260px; overflow: hidden; }
.detail-editor :deep(.ql-toolbar.ql-snow) { border: none; border-bottom: 1px solid #dcdfe6; background: #f9fafb; }
.detail-editor :deep(.ql-container.ql-snow) { border: none; min-height: 220px; }
.i18n-wrapper { margin-top: 12px; }
.i18n-editor { display: flex; flex-direction: column; gap: 6px; }
.i18n-editor-toolbar { display: flex; justify-content: flex-end; gap: 8px; }
.editor-metric { margin-top: 6px; color: #999; font-size: 12px; }
.i18n-dot { margin-left: 6px; width: 8px; height: 8px; background: #16a34a; display: inline-block; border-radius: 50%; }
.doc-head { display: flex; align-items: center; gap: 8px; }
.doc-empty { font-size: 12px; color: #999; }
.doc-size { color: #909399; }
.doc-mime { color: #999; }
.i18n-documents { display: flex; flex-direction: column; gap: 8px; }
.i18n-documents .doc-list { display: flex; flex-direction: column; gap: 8px; }
.i18n-documents .doc-item { background: var(--el-fill-color-light, #f5f7fa); }
.i18n-documents .doc-progress { margin-top: 6px; max-width: 240px; }
</style>
