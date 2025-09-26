<template>
  <div>
    <div class="filter-bar">
      <div class="filter-group">
        <el-button type="primary" @click="openEdit()" round size="small">新建类目</el-button>
        <el-button :disabled="selected.ids().length===0" @click="()=>batchSetActive(true)" size="small">批量启用</el-button>
        <el-button :disabled="!selected.ids().length" @click="()=>batchSetActive(false)" size="small">批量禁用</el-button>
        <el-button @click="exportCsv" size="small">导出 Excel</el-button>
        <el-button text size="small" :disabled="selected.ids().length===0" @click="selected.clear()">清空已选({{ selected.ids().length }})</el-button>
      </div>
      <div class="filter-group">
        <el-input v-model="q" size="small" placeholder="搜索名称/标识" style="width:200px" clearable @keyup.enter.native="onFilterChange" @clear="onFilterChange" />
        <el-select v-model="activeFilter" placeholder="启用状态" size="small" clearable style="width: 120px" @change="onFilterChange">
          <el-option label="全部" :value="undefined" />
          <el-option label="启用" :value="true" />
          <el-option label="禁用" :value="false" />
        </el-select>
        <span class="filter-label">显示</span>
        <el-switch v-model="showTrash" active-text="回收站" />
        <el-button size="small" @click="resetFilters" style="margin-left:8px">重置筛选</el-button>
      </div>
    </div>
    <el-skeleton v-if="loading" animated :rows="5" />
    <div v-else class="table-container table-sticky-header density-standard">
    <el-table ref="tableRef" :data="rows" style="width: 100%" size="small" height="520" stripe row-key="id" :reserve-selection="true" @selection-change="onSel">
      <el-table-column type="selection" width="48" />
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="图片" width="90">
        <template #default="scope">
          <img v-if="scope.row.image_url" :src="ensureAbsolute(scope.row.image_url)" style="width:48px;height:48px;object-fit:cover;border-radius:6px" />
          <span v-else style="color:#bbb;font-size:12px">无</span>
        </template>
      </el-table-column>
      <el-table-column prop="name" label="名称" />
      <el-table-column prop="slug" label="标识" />
      <el-table-column prop="sort_order" label="排序" width="80" />
      <el-table-column label="操作" width="220">
        <template #default="scope">
          <template v-if="!showTrash">
            <el-button link type="primary" size="small" @click="openEdit(scope.row)">编辑</el-button>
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

    <el-empty v-if="!loading && rows.length===0" description="暂无数据" />
    <div class="pager">
      <el-pagination background layout="prev, pager, next, sizes, total"
        :total="total" :page-size="size" :current-page="page"
        @current-change="p=>{page=p; load()}" @size-change="s=>{size=s; load()}" />
    </div>

    <el-dialog v-model="visible" :title="form.id? '编辑类目':'新建类目'" width="520px">
      <el-form label-width="90px" :model="form">
        <el-form-item label="名称"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="标识"><el-input v-model="form.slug" /></el-form-item>
        <el-form-item label="描述"><el-input type="textarea" v-model="form.description" /></el-form-item>
        <el-form-item label="封面图">
          <UploadImage v-model="form.image_url" :enableCrop="true" :cropAspect="4/3" />
        </el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort_order" :min="0" /></el-form-item>
        <el-form-item label="启用"><el-switch v-model="form.is_active" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible=false">取消</el-button>
        <el-button type="primary" @click="save" :loading="submitting">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref, onMounted, watch, nextTick } from 'vue';
import { useRoute } from 'vue-router';
import http from '../../api/http';
import UploadImage from '../../components/UploadImage.vue';
import * as XLSX from 'xlsx/xlsx.mjs';
import { useCrossPageSelection } from '../../composables/useCrossPageSelection';
import { resolveAssetUrl } from '../../utils/backend';

const rows = ref<any[]>([]);
const loading = ref(false);
const showTrash = ref(localStorage.getItem('categories:trash')==='true');
const q = ref<string>(localStorage.getItem('categories:q') || '');
const activeFilter = ref<boolean | undefined>(localStorage.getItem('categories:active') ? localStorage.getItem('categories:active')==='true' : undefined);
function persistFilters(){ localStorage.setItem('categories:q', q.value||''); localStorage.setItem('categories:active', String(activeFilter.value==null? '': activeFilter.value)); localStorage.setItem('categories:trash', String(showTrash.value)); }
function onFilterChange(){ page.value=1; persistFilters(); load(); }
const selected = useCrossPageSelection('table:categories:selectedIds');
const tableRef = ref();
function onSel(list:any[]){
  const idsOnPage = rows.value.map(r=>r.id);
  idsOnPage.forEach((id:number)=> selected.toggle(id, false));
  list.forEach((r:any)=> selected.toggle(r.id, true));
}
const page = ref(1); const size = ref(10); const total = ref(0);
const pageAdjusted = ref(false);

async function load(){
  loading.value = true;
  try {
    const url = showTrash.value ? '/admin/categories/trash' : '/admin/categories';
    const params:any = { page: page.value, size: size.value };
    if (!showTrash.value){ if (q.value) params.q = q.value; if (activeFilter.value!=null && activeFilter.value!==undefined) params.active = activeFilter.value; }
    const { data } = await http.get(url, { params });
    rows.value = data.data.content; total.value = data.data.totalElements;
    // 如果当前页超出范围，自动跳转到最后一页（仅调整一次，避免循环）
    if (rows.value.length === 0 && total.value > 0 && page.value > 1 && !pageAdjusted.value){
      pageAdjusted.value = true;
      page.value = Math.max(1, Math.ceil(total.value / size.value));
      await load();
      return;
    } else if (rows.value.length > 0) {
      pageAdjusted.value = false;
    }
    await nextTick(); selected.syncTableSelection(tableRef.value, rows.value, 'id');
  } catch (e: any) {
    (window as any).ElMessage && (window as any).ElMessage.error(e?.response?.data?.message || '加载类目数据失败');
  } finally { loading.value = false; }
}

const route = useRoute();
onMounted(()=>{ load(); if (route.query.create) openEdit(); });
watch(showTrash, ()=>{ page.value=1; onFilterChange(); });

const visible = ref(false);
const submitting = ref(false);
const form = reactive<any>({ id: null, name: '', slug: '', description: '', image_url: '', sort_order: 0, is_active: true });

function openEdit(row?: any){
  if (row) Object.assign(form, row);
  else Object.assign(form, { id: null, name: '', slug: '', description: '', image_url: '', sort_order: 0, is_active: true });
  visible.value = true;
}

async function save(){
  submitting.value = true;
  try {
    if (form.id) await http.put(`/admin/categories/${form.id}`, form);
    else await http.post('/admin/categories', form);
    visible.value = false; load();
  } finally { submitting.value = false; }
}

async function remove(row: any){
  await http.delete(`/admin/categories/${row.id}`);
  load();
}

function exportCsv(){
  const data = [['ID','名称','标识','排序'], ...rows.value.map(r => [r.id, r.name, r.slug, r.sort_order])];
  const ws = XLSX.utils.aoa_to_sheet(data);
  const wb = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(wb, ws, '类目');
  XLSX.writeFile(wb, 'categories.xlsx');
}

async function restore(row:any){ await http.put(`/admin/categories/${row.id}/restore`); load(); }
async function purge(row:any){ await http.delete(`/admin/categories/${row.id}/purge`); load(); }
async function batchSetActive(active:boolean){ const ids = selected.ids(); await http.put('/admin/categories/batch/status', ids, { params: { active } }); selected.clear(); load(); }

function resetFilters(){
  q.value=''; activeFilter.value = undefined; showTrash.value = false; page.value = 1; pageAdjusted.value = false;
  persistFilters();
  load();
}

function ensureAbsolute(url?: string){
  return resolveAssetUrl(url) as any;
}
</script>

<style scoped>
.toolbar { margin-bottom: 12px; }
.pager { margin-top: 12px; display: flex; justify-content: flex-end; }
</style>
