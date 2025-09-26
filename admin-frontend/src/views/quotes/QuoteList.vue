<template>
  <div :class="['table-page', densityClass]">
    <div class="filter-bar">
      <div class="filter-group">
        <span class="filter-label">状态</span>
        <el-select v-model="status" placeholder="全部" style="width: 180px" @change="load" size="small">
          <el-option label="全部" :value="undefined" />
          <el-option label="新建" value="new" />
          <el-option label="已报价" value="quoted" />
          <el-option label="跟进中" value="follow_up" />
          <el-option label="成交" value="won" />
          <el-option label="丢单" value="lost" />
        </el-select>
      </div>
      <div class="filter-group">
        <ColumnPicker :columns="columns" v-model="colArray" :defaults="columns.map(c=>c.prop)" />
        <el-radio-group v-model="density" size="small">
          <el-radio-button label="standard">标准</el-radio-button>
          <el-radio-button label="compact">紧凑</el-radio-button>
        </el-radio-group>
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
    <div class="table-container table-sticky-header">
    <el-table :data="rows" style="width: 100%" size="small" height="520" v-loading="loading" stripe
              @header-dragend="onColDragEnd">
      <el-table-column v-if="show('id')" column-key="id" prop="id" label="ID" :width="colW('id',70)" />
      <el-table-column v-if="show('company_name')" column-key="company_name" prop="company_name" label="公司" show-overflow-tooltip :width="colW('company_name')" />
      <el-table-column v-if="show('contact_person')" column-key="contact_person" prop="contact_person" label="联系人" :width="colW('contact_person')" />
      <el-table-column v-if="show('email')" column-key="email" prop="email" label="邮箱" show-overflow-tooltip :width="colW('email')" />
      <el-table-column v-if="show('product_category')" column-key="product_category" prop="product_category" label="品类" show-overflow-tooltip :width="colW('product_category')" />
      <el-table-column v-if="show('quantity')" column-key="quantity" prop="quantity" label="数量" :width="colW('quantity',100)" />
      <el-table-column v-if="show('urgency')" column-key="urgency" prop="urgency" label="紧迫度" :width="colW('urgency',140)">
        <template #default="s">
          <el-tag size="small">{{ tUrgency(s.row.urgency) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column v-if="show('status')" column-key="status" prop="status" label="状态" :width="colW('status',140)">
        <template #default="s">
          <el-tag :type="statusTagType(s.row.status)" size="small">{{ tStatus(s.row.status) }}</el-tag>
        </template>
      </el-table-column>
      <el-table-column label="操作" width="240">
        <template #default="scope">
          <el-select v-model="scope.row.status" style="width: 140px" size="small" @change="s=>updateStatus(scope.row, s)">
            <el-option label="新建" value="new" />
            <el-option label="已报价" value="quoted" />
            <el-option label="跟进中" value="follow_up" />
            <el-option label="成交" value="won" />
            <el-option label="丢单" value="lost" />
          </el-select>
          <el-button link type="primary" size="small" @click="openEdit(scope.row)">编辑</el-button>
        </template>
      </el-table-column>
    </el-table>
    </div>

    <div class="pager">
      <el-pagination background layout="prev, pager, next, sizes, total"
        :total="total" :page-size="size" :current-page="page"
        @current-change="p=>{page=p; load()}" @size-change="s=>{size=s; load()}" />
    </div>

    <el-dialog v-model="visible" title="编辑报价" width="720px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="分配给"><el-input v-model="form.assigned_to" placeholder="用户ID" /></el-form-item>
        <el-form-item label="报价金额"><el-input v-model="form.quoted_amount" placeholder="金额" /></el-form-item>
        <el-form-item label="内部备注"><el-input type="textarea" v-model="form.internal_notes" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible=false">取消</el-button>
        <el-button type="primary" @click="save" :loading="submitting">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, watch } from 'vue';
import http from '../../api/http';
import * as XLSX from 'xlsx/xlsx.mjs';
import { listSavedFilters, saveFilter, removeFilter } from '../../utils/savedFilters';
import ColumnPicker from '../../components/ColumnPicker.vue';

const loading = ref(false);
const rows = ref<any[]>([]);
const page = ref(1); const size = ref(10); const total = ref(0);
const status = ref<string | undefined>(undefined);
const density = ref<'standard'|'compact'>((localStorage.getItem('table:density:quotes') as any) || 'standard');
const densityClass = computed(()=> density.value==='compact'? 'density-compact' : 'density-standard');
function setDensity(d:'standard'|'compact'){ density.value = d; localStorage.setItem('table:density:quotes', d); }
const columns = [
  { prop: 'id', label: 'ID' },
  { prop: 'company_name', label: '公司' },
  { prop: 'contact_person', label: '联系人' },
  { prop: 'email', label: '邮箱' },
  { prop: 'product_category', label: '品类' },
  { prop: 'quantity', label: '数量' },
  { prop: 'urgency', label: '紧迫度' },
  { prop: 'status', label: '状态' }
];
const visibleCols = ref<string[]>((localStorage.getItem('table:quotes:cols')||columns.map(c=>c.prop).join(',')) .split(',').filter(Boolean));
const show = (p:string)=> visibleCols.value.includes(p);
watch(visibleCols, (v)=> localStorage.setItem('table:quotes:cols', v.join(',')), { deep: true });

// Saved filters
const SAVE_KEY = 'filters:quotes';
const saveName = ref('');
const saved = ref(listSavedFilters<{status?: string}>(SAVE_KEY));
function doSaveFilter(){
  const name = saveName.value.trim(); if (!name) return;
  saveFilter(SAVE_KEY, name, { status: status.value });
  saved.value = listSavedFilters(SAVE_KEY); saveName.value='';
}
function applyFilter(v: {status?: string}){
  status.value = v?.status as any; load();
}
function clearSaved(){ localStorage.removeItem(SAVE_KEY); saved.value = []; }

// 列宽记忆
const COLW_KEY = 'table:colwidths:quotes';
const colWidths = ref<Record<string, number>>(JSON.parse(localStorage.getItem(COLW_KEY) || '{}'));
function colW(key: string, d?: number){ return colWidths.value[key] || d; }
function onColDragEnd(newWidth: number, oldWidth: number, column: any){
  const key = column?.columnKey || column?.property; if (!key) return;
  colWidths.value = { ...colWidths.value, [key]: newWidth };
  localStorage.setItem(COLW_KEY, JSON.stringify(colWidths.value));
}

async function load(){
  loading.value = true;
  try {
    const { data } = await http.get('/admin/quotes', { params: { page: page.value, size: size.value, status: status.value } });
    rows.value = data.data.content; total.value = data.data.totalElements;
  } catch (e: any) {
    (window as any).ElMessage && (window as any).ElMessage.error(e?.response?.data?.message || '加载报价数据失败');
  } finally { loading.value = false; }
}
onMounted(load);

function tStatus(s: string){
  switch(s){
    case 'new': return '新建';
    case 'quoted': return '已报价';
    case 'follow_up': return '跟进中';
    case 'won': return '成交';
    case 'lost': return '丢单';
    default: return s;
  }
}
function statusTagType(s: string){
  switch(s){
    case 'won': return 'success';
    case 'lost': return 'danger';
    case 'quoted': return 'warning';
    case 'follow_up': return 'info';
    default: return '';
  }
}
function tUrgency(u: string){
  switch(u){
    case 'immediate': return '立刻';
    case 'within_week': return '一周内';
    case 'within_month': return '一月内';
    case 'flexible': return '不确定';
    default: return u;
  }
}

async function updateStatus(row: any, s: string){
  await http.put(`/admin/quotes/${row.id}/status`, null, { params: { status: s } });
}

const visible = ref(false); const submitting = ref(false);
const form = reactive<any>({ id: null, assigned_to: '', quoted_amount: '', internal_notes: '' });

function openEdit(row: any){ Object.assign(form, row); visible.value = true; }

async function save(){
  submitting.value = true;
  try {
    await http.put(`/admin/quotes/${form.id}`, form);
    visible.value = false; load();
  } finally { submitting.value = false; }
}

function exportExcel(){
  const data = [["ID","公司","联系人","邮箱","品类","数量","紧迫度","状态","创建时间"],
    ...rows.value.map(r=>[r.id,r.company_name,r.contact_person,r.email,r.product_category,r.quantity,r.urgency,r.status,r.created_at])];
  const ws = XLSX.utils.aoa_to_sheet(data);
  const wb = XLSX.utils.book_new();
  XLSX.utils.book_append_sheet(wb, ws, '报价');
  XLSX.writeFile(wb, 'quotes.xlsx');
}
</script>

<style scoped>
.toolbar { margin-bottom: 12px; display: flex; gap: 12px; }
.pager { margin-top: 12px; display: flex; justify-content: flex-end; }
</style>
