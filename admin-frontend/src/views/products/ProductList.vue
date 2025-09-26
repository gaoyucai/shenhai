<template>
  <div :class="['table-page', densityClass]">
    <div class="filter-bar">
      <div class="filter-group">
        <el-button type="primary" @click="openEdit()" round size="small">新建产品</el-button>
      </div>
      <el-button :disabled="!selected.ids().length" @click="batchDelete">批量删除</el-button>
      <el-button :disabled="!selected.ids().length" @click="()=>batchSetActive(true)">批量启用</el-button>
      <el-button :disabled="!selected.ids().length" @click="()=>batchSetActive(false)">批量禁用</el-button>
      <el-button :disabled="!selected.ids().length" @click="()=>batchSetFeatured(true)">设为推荐</el-button>
      <el-button :disabled="!selected.ids().length" @click="()=>batchSetFeatured(false)">取消推荐</el-button>
      
      <el-button @click="exportCsv">导出 Excel</el-button>
      <el-button text size="small" :disabled="!selected.ids().length" @click="selected.clear()">清空已选({{ selected.ids().length }})</el-button>
      <div class="filter-group">
        <ColumnPicker :columns="columns" v-model="visibleCols" :defaults="defaultCols" />
        <el-radio-group v-model="density" size="small">
          <el-radio-button label="standard">标准</el-radio-button>
          <el-radio-button label="compact">紧凑</el-radio-button>
        </el-radio-group>
      </div>
      <div class="filter-group">
        <el-input v-model="q" placeholder="搜索名称/标识" size="small" style="width: 200px" clearable @keyup.enter.native="onFilterChange" @clear="onFilterChange" />
        <el-select v-model="activeFilter" placeholder="启用状态" size="small" clearable style="width: 120px" @change="onFilterChange">
          <el-option label="启用" :value="true" />
          <el-option label="禁用" :value="false" />
        </el-select>
        <el-select v-model="featuredFilter" placeholder="推荐" size="small" clearable style="width: 120px" @change="onFilterChange">
          <el-option label="推荐" :value="true" />
          <el-option label="非推荐" :value="false" />
        </el-select>
      </div>
      <div class="filter-group">
        <el-input v-model="saveName" placeholder="保存为筛选" style="width: 180px" @keyup.enter.native="doSaveFilter" size="small" />
        <el-button size="small" type="primary" plain round @click="doSaveFilter">保存</el-button>
        <el-dropdown v-if="saved.length">
          <span class="el-dropdown-link">已保存</span>
          <template #dropdown>
            <el-dropdown-menu>
              <el-dropdown-item v-for="f in saved" :key="f.name" @click="applyFilter(f.value)">{{ f.name }}</el-dropdown-item>
              <el-dropdown-item divided @click="clearSaved">清空保存</el-dropdown-item>
            </el-dropdown-menu>
          </template>
        </el-dropdown>
      </div>
    </div>
    <div class="subbar">
      <el-switch v-model="showTrash" active-text="显示回收站" />
    </div>
    <el-skeleton v-if="loading" animated :rows="5" />
    <div v-else class="table-container table-sticky-header">
    <el-table ref="tableRef" :data="rows" size="small" style="width: 100%" height="520" stripe row-key="id" :reserve-selection="true" @selection-change="onSel"
              @header-dragend="onColDragEnd">
      <el-table-column type="selection" width="48" />
      <el-table-column label="图片" width="90">
        <template #default="scope">
          <img v-if="scope.row.image_url" :src="ensureAbsolute(scope.row.image_url)" style="width:48px;height:48px;object-fit:cover;border-radius:6px" />
          <span v-else style="color:#bbb;font-size:12px">无</span>
        </template>
      </el-table-column>
      <el-table-column v-if="show('id')" column-key="id" prop="id" label="ID" :width="colW('id',70)" />
      <el-table-column v-if="show('name')" column-key="name" prop="name" label="产品名" show-overflow-tooltip :width="colW('name')" />
      <el-table-column v-if="show('slug')" column-key="slug" prop="slug" label="标识" show-overflow-tooltip :width="colW('slug')" />
      <el-table-column v-if="show('category_id')" column-key="category_id" prop="category_id" label="类目ID" :width="colW('category_id',100)" />
      <el-table-column v-if="show('is_featured')" prop="is_featured" label="推荐" width="90">
        <template #default="s"><el-tag v-if="s.row.is_featured" type="success">是</el-tag><span v-else>否</span></template>
      </el-table-column>
      <el-table-column v-if="show('sort_order')" column-key="sort_order" prop="sort_order" label="排序" :width="colW('sort_order',90)" />
      <el-table-column label="操作" width="260">
        <template #default="scope">
          <template v-if="!showTrash">
            <el-button link type="primary" size="small" @click="openEdit(scope.row)">编辑</el-button>
            <el-button link size="small" @click="toggleFeatured(scope.row)">{{ scope.row.is_featured ? '取消推荐' : '设为推荐' }}</el-button>
            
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
    <EmptyState v-if="!loading && rows.length===0" title="暂无产品" desc="点击‘新建产品’来创建第一条数据吧" />
    <div class="pager">
      <el-pagination background layout="prev, pager, next, sizes, total" :total="total" :page-size="size" :current-page="page" @current-change="p=>{page=p; load()}" @size-change="s=>{size=s; load()}" />
    </div>

  <el-dialog v-model="visible" :title="form.id? '编辑产品':'新建产品'" width="900px" :append-to-body="true" :destroy-on-close="true">
      <el-form :model="form" label-width="100px" label-position="left" class="form-grid">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="标识">
          <el-input v-model="form.slug" @input="onSlugInput" />
          <div style="margin-top:4px;font-size:12px;color:#999">
            <template v-if="slugChecking">正在检查可用性…</template>
            <template v-else-if="slugAvailable===true"><span style="color:#16a34a">可用</span></template>
            <template v-else-if="slugAvailable===false"><span style="color:#dc2626">已占用</span></template>
          </div>
        </el-form-item>
        <el-form-item label="类目">
          <el-select v-model="form.category_id" filterable style="width: 100%">
            <el-option v-for="c in categories" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="form.price" :min="0" :precision="2" :step="0.1" />
          <el-select v-model="form.currency" placeholder="币种" style="margin-left:8px;width:120px">
            <el-option label="CNY" value="CNY" />
            <el-option label="USD" value="USD" />
            <el-option label="EUR" value="EUR" />
          </el-select>
        </el-form-item>
        <el-form-item label="主图"><UploadImage v-model="form.image_url" :enableCrop="true" :cropAspect="1" /></el-form-item>
        <el-form-item label="简介"><el-input v-model="form.description" type="textarea" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort_order" :min="0" /></el-form-item>
        <el-form-item label="启用"><el-switch v-model="form.is_active" /></el-form-item>
      </el-form>

      <el-divider>多语言内容</el-divider>
      <el-tabs v-model="i18nLang" type="border-card">
        <el-tab-pane name="zh">
          <template #label>
            <span>中文(zh)</span>
            <span v-if="i18nCoverage.zh" style="margin-left:6px;width:8px;height:8px;background:#16a34a;display:inline-block;border-radius:50%" />
          </template>
        </el-tab-pane>
        <el-tab-pane name="en">
          <template #label>
            <span>English(en)</span>
            <span v-if="i18nCoverage.en" style="margin-left:6px;width:8px;height:8px;background:#16a34a;display:inline-block;border-radius:50%" />
          </template>
        </el-tab-pane>
        <el-tab-pane name="ja">
          <template #label>
            <span>日本語(ja)</span>
            <span v-if="i18nCoverage.ja" style="margin-left:6px;width:8px;height:8px;background:#16a34a;display:inline-block;border-radius:50%" />
          </template>
        </el-tab-pane>
        <el-tab-pane name="de">
          <template #label>
            <span>Deutsch(de)</span>
            <span v-if="i18nCoverage.de" style="margin-left:6px;width:8px;height:8px;background:#16a34a;display:inline-block;border-radius:50%" />
          </template>
        </el-tab-pane>
      </el-tabs>
      <div style="margin-top:12px">
        <el-form :model="i18nForm" label-width="100px">
          <el-form-item label="名称"><el-input v-model="i18nForm.name" placeholder="当前语言名称" /></el-form-item>
          <el-form-item label="简介"><el-input v-model="i18nForm.short_description" type="textarea" placeholder="当前语言简介" /></el-form-item>
          <el-form-item label="描述"><el-input v-model="i18nForm.description" type="textarea" placeholder="当前语言描述" /></el-form-item>
          <el-form-item label="详细介绍">
            <div style="width:100%">
              <div style="display:flex;gap:8px;justify-content:flex-end;margin-bottom:6px">
                <el-button size="small" @click="i18nForm.detailed_description = ''">清空</el-button>
              </div>
              <QuillEditor v-if="visible && quillReady" v-model:content="i18nForm.detailed_description" :toolbar="quillToolbar" content-type="html" theme="snow" style="height: 200px" />
              <div style="margin-top:6px;color:#999;font-size:12px">字符：{{ i18nDetailChars }}</div>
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
        <div style="position:sticky;bottom:0;display:flex;gap:8px;justify-content:flex-end;background:var(--el-bg-color);padding-top:8px">
          <el-button @click="visible=false">取消</el-button>
          <el-button @click="saveI18n" :loading="savingI18n">保存当前语言</el-button>
          <el-button type="primary" :loading="submitting" @click="save">保存基础信息</el-button>
        </div>
      </template>
    </el-dialog>

  
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, watch, nextTick, defineAsyncComponent } from 'vue';
import { useRoute } from 'vue-router';
import { listSavedFilters, saveFilter } from '../../utils/savedFilters';
import http from '../../api/http';
import UploadImage from '../../components/UploadImage.vue';
import * as XLSX from 'xlsx/xlsx.mjs';
const QuillEditor = defineAsyncComponent(async () => {
  await ensureQuillReady();
  const mod:any = await import('@vueup/vue-quill');
  return mod.QuillEditor;
});
import EmptyState from '../../components/EmptyState.vue';
import ColumnPicker from '../../components/ColumnPicker.vue';
import { useCrossPageSelection } from '../../composables/useCrossPageSelection';
import { useRouter } from 'vue-router';
import { resolveAssetUrl } from '../../utils/backend';

const rows = ref<any[]>([]); const loading = ref(false);
const router = useRouter();
const showTrash = ref(localStorage.getItem('products:trash')==='true');
const selected = useCrossPageSelection('table:products:selectedIds');
const tableRef = ref();
function onSel(list:any[]){
  const idsOnPage = rows.value.map(r=>r.id);
  idsOnPage.forEach((id:number)=> selected.toggle(id, false));
  list.forEach((r:any)=> selected.toggle(r.id, true));
}
const columns = [
  { prop:'id', label:'ID' },
  { prop:'name', label:'产品名' },
  { prop:'slug', label:'标识' },
  { prop:'category_id', label:'类目ID' },
  { prop:'is_featured', label:'推荐' },
  { prop:'sort_order', label:'排序' }
];
const defaultCols = ['id','name','slug','category_id','is_featured','sort_order'];
const visibleCols = ref<string[]>((localStorage.getItem('table:products:cols')|| defaultCols.join(',')).split(',').filter(Boolean));
const show = (p:string)=> visibleCols.value.includes(p);
watch(visibleCols, (v)=> localStorage.setItem('table:products:cols', v.join(',')), { deep: true });
const density = ref<'standard'|'compact'>((localStorage.getItem('table:density:products') as any) || 'standard');
const densityClass = computed(()=> density.value==='compact'? 'density-compact' : 'density-standard');
function setDensity(d:'standard'|'compact'){ density.value = d; localStorage.setItem('table:density:products', d); }
// Saved filters（主要保存回收站开关和列显示）
const SAVE_KEY = 'filters:products';
const saveName = ref('');
const saved = ref(listSavedFilters<{showTrash?: boolean, cols?: string[]}>(SAVE_KEY));
function doSaveFilter(){
  const name = saveName.value.trim(); if (!name) return;
  saveFilter(SAVE_KEY, name, { showTrash: showTrash.value, cols: Array.from(visibleCols) });
  saved.value = listSavedFilters(SAVE_KEY); saveName.value='';
}
function applyFilter(v: {showTrash?: boolean, cols?: string[]}){
  showTrash.value = !!v?.showTrash;
  if (v?.cols && v.cols.length){
    visibleCols.value = [...v.cols];
    localStorage.setItem('table:products:cols', v.cols.join(','));
  }
  // 重新加载
  load();
}
function clearSaved(){ localStorage.removeItem(SAVE_KEY); saved.value = []; }

// 搜索与状态筛选（持久化）
const q = ref<string>(localStorage.getItem('products:q') || '');
const activeFilter = ref<boolean | undefined>(localStorage.getItem('products:active') ? localStorage.getItem('products:active')==='true' : undefined);
const featuredFilter = ref<boolean | undefined>(localStorage.getItem('products:featured') ? localStorage.getItem('products:featured')==='true' : undefined);
function persistFilters(){
  localStorage.setItem('products:q', q.value||'');
  localStorage.setItem('products:active', String(activeFilter.value==null? '': activeFilter.value));
  localStorage.setItem('products:featured', String(featuredFilter.value==null? '': featuredFilter.value));
  localStorage.setItem('products:trash', String(showTrash.value));
}
function onFilterChange(){ page.value=1; persistFilters(); load(); }

// 列宽记忆
const COLW_KEY = 'table:colwidths:products';
const colWidths = ref<Record<string, number>>(JSON.parse(localStorage.getItem(COLW_KEY) || '{}'));
function colW(key: string, d?: number){ return colWidths.value[key] || d; }
function onColDragEnd(newWidth: number, oldWidth: number, column: any){
  const key = column?.columnKey || column?.property; if (!key) return;
  colWidths.value = { ...colWidths.value, [key]: newWidth };
  localStorage.setItem(COLW_KEY, JSON.stringify(colWidths.value));
}
const page = ref(1); const size = ref(10); const total = ref(0);
const categories = ref<any[]>([]);
function categorySlugById(id:any){
  const m = categories.value.find((c:any)=> String(c.id)===String(id));
  return m?.slug || m?.name || String(id||'');
}

async function load(){
  loading.value = true;
  try {
    const url = showTrash.value ? '/admin/products/trash' : '/admin/products';
    const params:any = { page: page.value, size: size.value };
    if (!showTrash.value){ if (q.value) params.q = q.value; if (activeFilter.value!=null && activeFilter.value!==undefined) params.active = activeFilter.value; if (featuredFilter.value!=null && featuredFilter.value!==undefined) params.featured = featuredFilter.value; }
    const { data } = await http.get(url, { params });
    rows.value = data.data.content; total.value = data.data.totalElements;
    await nextTick(); selected.syncTableSelection(tableRef.value, rows.value, 'id');
  } catch (e: any) {
    (window as any).ElMessage && (window as any).ElMessage.error(e?.response?.data?.message || '加载产品数据失败');
  } finally { loading.value = false; }
}
async function loadCategories(){ const { data } = await http.get('/admin/categories', { params: { page: 1, size: 100 } }); categories.value = data.data.content; }
const route = useRoute();
onMounted(()=>{ load(); loadCategories(); if (route.query.create) openEdit(); });

watch(showTrash, ()=>{ page.value=1; onFilterChange(); });

const visible = ref(false); const submitting = ref(false);
const quillReady = ref(false);
const i18nDirty = ref(false);
let i18nTimer:any=null;
let skipI18nWatch = false;
async function ensureQuillReady(){
  try{
    if ((window as any).Quill) { quillReady.value = true; return; }
    const mod:any = await import('quill');
    const Q:any = mod?.default || mod;
    (window as any).Quill = Q;
    quillReady.value = true;
  } catch(e){
    quillReady.value = false;
  }
}
const defaultForm = { id:null, name:'', slug:'', category_id:null, image_url:'', description:'', detailed_description:'', price:null as number|null, currency:'CNY', is_featured:false, sort_order:0, is_active:true };
const form = reactive<any>({ ...defaultForm });
const slugChecking = ref(false);
const slugAvailable = ref<boolean|null>(null);
let slugTimer: any = null;
function slugify(input: string){
  return (input||'')
    .toLowerCase()
    .trim()
    .replace(/[\s_]+/g, '-')
    .replace(/[^a-z0-9-]/g, '')
    .replace(/-+/g, '-')
    .replace(/^-+|-+$/g, '');
}
watch(()=>form.name, (v)=>{
  if (!form.id && (!form.slug || form.slug.length<2)){
    form.slug = slugify(v||'');
  }
});
async function checkSlugUnique(){
  const slug = (form.slug||'').trim();
  if (!slug){ slugAvailable.value = null; return; }
  slugChecking.value = true; slugAvailable.value = null;
  try{
    const { data } = await http.get('/admin/products/check-slug', { params: { slug, excludeId: form.id||'' } });
    slugAvailable.value = !!data?.data?.available;
  } catch(e){ slugAvailable.value = null; }
  finally{ slugChecking.value = false; }
}
function onSlugInput(){
  form.slug = slugify(form.slug||'');
  if (slugTimer) clearTimeout(slugTimer);
  slugTimer = setTimeout(checkSlugUnique, 500);
}
async function openEdit(row?: any){
  try{
    const base:any = { ...defaultForm };
    if (row && typeof row === 'object'){
      base.id = row.id ?? null;
      base.name = row.name ?? '';
      base.slug = row.slug ?? '';
      base.category_id = row.category_id ?? null;
      base.image_url = row.image_url ?? '';
      base.description = row.description ?? '';
      base.detailed_description = row.detailed_description ?? '';
      base.price = (row.price ?? null);
      base.currency = row.currency ?? 'CNY';
      base.is_featured = !!row.is_featured;
      base.sort_order = row.sort_order ?? 0;
      base.is_active = (row.is_active ?? true);
    }
    Object.assign(form, base);
    // 重置多语言编辑状态
    i18nLang.value = 'zh';
    skipI18nWatch = true;
    Object.assign(i18nForm, createI18nDefaults());
    i18nDirty.value = false;
    await nextTick();
    skipI18nWatch = false;
    await refreshI18nCoverage(base.id ?? 0);
    await ensureQuillReady();
    visible.value = true;
  } catch(e){
    visible.value = true;
  }
}
async function save(){ submitting.value=true; try{ if(form.id) await http.put(`/admin/products/${form.id}`, form); else await http.post('/admin/products', form); visible.value=false; load(); } finally { submitting.value=false; } }
async function remove(row: any){ await http.delete(`/admin/products/${row.id}`); load(); }
async function batchDelete(){ const ids = selected.ids(); for(const id of ids){ await http.delete(`/admin/products/${id}`);} selected.clear(); load(); }
async function restore(row:any){ await http.put(`/admin/products/${row.id}/restore`); load(); }
async function purge(row:any){ await http.delete(`/admin/products/${row.id}/purge`); load(); }
async function batchSetActive(active:boolean){ const ids = selected.ids(); await http.put('/admin/products/batch/status', ids, { params: { active } }); selected.clear(); load(); }
async function batchSetFeatured(featured:boolean){
  const ids = selected.ids();
  if (!ids.length) return;
  try {
    await http.put('/admin/products/batch/featured', ids, { params: { featured } });
    (window as any).ElMessage && (window as any).ElMessage.success(featured ? '已设为推荐' : '已取消推荐');
  } catch (e:any) {
    (window as any).ElMessage && (window as any).ElMessage.error(e?.response?.data?.message || '操作失败');
  } finally {
    selected.clear();
    load();
  }
}

async function toggleFeatured(row: any){
  if (!row?.id) return;
  const target = !row.is_featured;
  try {
    await http.put('/admin/products/batch/featured', [row.id], { params: { featured: target } });
    (window as any).ElMessage && (window as any).ElMessage.success(target ? '已设为推荐' : '已取消推荐');
  } catch (e:any) {
    (window as any).ElMessage && (window as any).ElMessage.error(e?.response?.data?.message || '操作失败');
  } finally {
    load();
  }
}
function exportCsv(){
  const data = [['ID','产品名','标识','类目ID','推荐','排序'], ...rows.value.map(r=>[r.id,r.name,r.slug,r.category_id,r.is_featured?'是':'否',r.sort_order])];
  const ws = XLSX.utils.aoa_to_sheet(data);
  const wb = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(wb, ws, '产品');
  XLSX.writeFile(wb, 'products.xlsx');
}

// i18n 编辑逻辑
const i18nLang = ref<'zh'|'en'|'ja'|'de'>('zh');
const createI18nDefaults = () => ({ name:'', short_description:'', description:'', detailed_description:'', seo_title:'', seo_description:'', documents: [] as any[] });
const i18nForm = reactive<any>(createI18nDefaults());
const savingI18n = ref(false);
const i18nCoverage = reactive<Record<'zh'|'en'|'ja'|'de', boolean>>({ zh:false, en:false, ja:false, de:false });
const ALL_LANGS: Array<'zh'|'en'|'ja'|'de'> = ['zh','en','ja','de'];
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

const computeCoverage = (payload: any) => {
  if (!payload) return false;
  return !!(
    payload.name ||
    payload.short_description ||
    payload.description ||
    payload.detailed_description ||
    (Array.isArray(payload.documents) && payload.documents.length)
  );
};

watch(() => [
  i18nForm.name,
  i18nForm.short_description,
  i18nForm.description,
  i18nForm.detailed_description,
  Array.isArray(i18nForm.documents) ? i18nForm.documents.length : 0
], () => {
  if (skipI18nWatch) return;
  i18nCoverage[i18nLang.value] = computeCoverage(i18nForm);
}, { deep: true });
watch(i18nLang, (v)=> localStorage.setItem('products:i18n:lang', v));
onMounted(()=>{ const last = localStorage.getItem('products:i18n:lang') as any; if (last) i18nLang.value = last; });
watch(() => i18nLang.value, async (v) => { if (!form.id) return; await loadI18n(v); });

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

async function loadI18n(lang:string){
  if (!form.id) return;
  skipI18nWatch = true;
  try {
    const { data } = await http.get(`/admin/products/${form.id}/i18n`, { params: { lang } });
    const payload = data?.data || {};
    const docs = Array.isArray(payload.documents) ? payload.documents.map(normalizeI18nDoc).filter(Boolean) : [];
    Object.assign(i18nForm, createI18nDefaults(), payload, { documents: docs });
    i18nCoverage[lang as 'zh'|'en'|'ja'|'de'] = computeCoverage({ ...payload, documents: docs });
    i18nDirty.value = false;
  } catch {
    Object.assign(i18nForm, createI18nDefaults());
    i18nDirty.value = false;
    i18nCoverage[lang as 'zh'|'en'|'ja'|'de'] = false;
  } finally {
    await nextTick();
    skipI18nWatch = false;
  }
}

function buildI18nPayload(){
  const docs = Array.isArray(i18nForm.documents) ? i18nForm.documents.map((doc:any)=> normalizeI18nDoc(doc)).filter(Boolean) : [];
  return {
    name: i18nForm.name || '',
    short_description: i18nForm.short_description || '',
    description: i18nForm.description || '',
    detailed_description: i18nForm.detailed_description || '',
    seo_title: i18nForm.seo_title || '',
    seo_description: i18nForm.seo_description || '',
    documents: docs
  };
}

async function saveI18n(){
  if (!form.id) return;
  const payload = buildI18nPayload();
  savingI18n.value = true;
  try{
    await http.put(`/admin/products/${form.id}/i18n`, payload, { params: { lang: i18nLang.value } });
    (window as any).ElMessage && (window as any).ElMessage.success('当前语言已保存');
    i18nDirty.value = false;
    i18nCoverage[i18nLang.value] = computeCoverage(payload);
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
    let autoSaved = false;
    if (form.id) {
      const toSave = buildI18nPayload();
      try {
        await http.put(`/admin/products/${form.id}/i18n`, toSave, { params: { lang: i18nLang.value } });
        i18nCoverage[i18nLang.value] = computeCoverage(toSave);
        autoSaved = true;
      } catch (err:any) {
        uploadOptions?.onError?.(err);
        try { (window as any).ElMessage && (window as any).ElMessage.error(err?.response?.data?.message || err?.message || '附件保存失败'); } catch {}
      }
    }
    i18nDocProgress.value = 100;
    uploadOptions?.onProgress?.({ percent: 100 });
    uploadOptions?.onSuccess?.(payload, file);
    if (autoSaved) {
      try { (window as any).ElMessage && (window as any).ElMessage.success('附件已上传并保存'); } catch {}
    } else {
      try { (window as any).ElMessage && (window as any).ElMessage.success('附件上传成功'); } catch {}
    }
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

async function refreshI18nCoverage(productId: number){
  if (!productId){
    ALL_LANGS.forEach((lang)=>{ i18nCoverage[lang] = false; });
    return;
  }
  for (const lang of ALL_LANGS){
    try{
      const { data } = await http.get(`/admin/products/${productId}/i18n`, { params: { lang } });
      const payload = data?.data;
      if (payload){
        const docs = Array.isArray(payload.documents) ? payload.documents.map(normalizeI18nDoc).filter(Boolean) : [];
        i18nCoverage[lang] = computeCoverage({ ...payload, documents: docs });
      } else {
        i18nCoverage[lang] = false;
      }
    } catch {
      i18nCoverage[lang] = false;
    }
  }
}

function removeI18nDocument(idx: number){
  if (!Array.isArray(i18nForm.documents)) return;
  i18nForm.documents.splice(idx, 1);
}

function formatSize(size?: number | null){
  if (size == null || size <= 0) return '';
  if (size >= 1024 * 1024) return (size / (1024 * 1024)).toFixed(1) + ' MB';
  if (size >= 1024) return (size / 1024).toFixed(1) + ' KB';
  return size + ' B';
}

// 富文本增强：图片上传和字数统计（使用 toolbar prop，避免通过 modules 触发 Quill.register）
const quillToolbar = {
  container: [
    ['bold', 'italic', 'underline', 'strike'],
    [{ 'header': 1 }, { 'header': 2 }],
    [{ 'list': 'ordered' }, { 'list': 'bullet' }],
    [{ 'indent': '-1' }, { 'indent': '+1' }],
    [{ 'size': ['small', false, 'large', 'huge'] }],
    [{ 'color': [] }, { 'background': [] }],
    [{ 'align': [] }],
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

const i18nDetailChars = computed(() => (i18nForm.detailed_description || '').replace(/<[^>]+>/g, '').length);

function ensureAbsolute(url?: string){
  return resolveAssetUrl(url) as any;
}

// 预览与发布逻辑已移除

// 键盘快捷键与离开提醒
function onKeydown(e: KeyboardEvent){
  const isSave = (e.ctrlKey || e.metaKey) && e.key.toLowerCase()==='s';
  const isSaveClose = (e.ctrlKey || e.metaKey) && e.key.toLowerCase()==='enter';
  if (visible.value && (isSave || isSaveClose)){
    e.preventDefault();
    if (isSaveClose){ save().then(()=> visible.value=false); } else { save(); }
  }
}
onMounted(()=>{
  window.addEventListener('keydown', onKeydown);
  window.addEventListener('beforeunload', (ev:any)=>{
    if (!visible.value || !i18nDirty.value) return;
    ev.preventDefault(); ev.returnValue='';
  });
});

// i18n 自动保存（防抖）
watch(i18nForm, ()=>{
  if (!form.id || skipI18nWatch) return;
  i18nDirty.value = true;
  if (i18nTimer) clearTimeout(i18nTimer);
  i18nTimer = setTimeout(()=>{ saveI18n(); }, 1500);
}, { deep: true });
</script>

<style scoped>
.toolbar { margin-bottom: 12px; }
.pager { margin-top: 12px; display: flex; justify-content: flex-end; }
.form-grid :deep(.el-form-item){ margin-right: 12px; }
.table-page { transition: all .2s ease; }
.i18n-documents { display: flex; flex-direction: column; gap: 8px; }
.i18n-documents .doc-list { display: flex; flex-direction: column; gap: 8px; }
.i18n-documents .doc-item { border: 1px solid var(--el-border-color-light, #ebeef5); border-radius: 6px; padding: 8px 12px; background: var(--el-fill-color-light, #f5f7fa); display: flex; flex-direction: column; gap: 6px; }
.i18n-documents .doc-head { display: flex; align-items: center; gap: 8px; }
.i18n-documents .doc-meta { display: flex; align-items: center; gap: 12px; font-size: 12px; color: #666; }
.i18n-documents .doc-meta a { color: var(--el-color-primary); }
.i18n-documents .doc-size { color: #909399; }
.i18n-documents .doc-mime { color: #999; }
.i18n-documents .doc-empty { font-size: 12px; color: #999; }
.i18n-documents .doc-progress { margin-top: 6px; max-width: 240px; }
</style>
