<template>
  <div :class="['table-page', densityClass]">
    <div class="filter-bar">
      <div class="filter-group">
        <el-button type="primary" @click="openCreate" round size="small">新建管理员</el-button>
        <el-button size="small" :disabled="selected.ids().length===0" @click="batchSetActive(true)">批量启用</el-button>
        <el-button size="small" :disabled="selected.ids().length===0" @click="batchSetActive(false)">批量禁用</el-button>
        <el-button text size="small" :disabled="selected.ids().length===0" @click="selected.clear()">清空已选({{ selected.ids().length }})</el-button>
      </div>
      <div class="filter-group">
        <el-input v-model="q" size="small" placeholder="搜索用户名/邮箱/姓名（回车或点搜索）" style="width:260px" clearable @keyup.enter.native="onFilterChange" @clear="onFilterChange" />
        <el-button size="small" @click="onFilterChange">搜索</el-button>
        <el-select v-model="roleFilter" placeholder="角色" size="small" clearable style="width: 140px" @change="onFilterChange">
          <el-option label="超级管理员" value="super_admin" />
          <el-option label="管理员" value="admin" />
          <el-option label="编辑" value="editor" />
          <el-option label="访客" value="viewer" />
        </el-select>
        <el-select v-model="activeFilter" placeholder="启用状态" size="small" clearable style="width: 120px" @change="onFilterChange">
          <el-option label="启用" :value="true" />
          <el-option label="禁用" :value="false" />
        </el-select>
        <el-button text size="small" @click="resetFilters">重置筛选</el-button>
        <ColumnPicker :columns="columns" v-model="colArray" :defaults="defaultCols" />
        <el-radio-group v-model="density" size="small">
          <el-radio-button label="standard">标准</el-radio-button>
          <el-radio-button label="compact">紧凑</el-radio-button>
        </el-radio-group>
      </div>
    </div>
    <div class="table-container table-sticky-header">
    <el-table ref="tableRef" :data="rows" size="small" v-loading="loading" style="width: 100%" height="520" stripe row-key="id" :reserve-selection="true" @selection-change="onSel" @header-dragend="onColDragEnd">
      <el-table-column type="selection" width="48" />
      <el-table-column v-if="show('id')" column-key="id" prop="id" label="ID" :width="colW('id',70)" />
      <el-table-column v-if="show('username')" column-key="username" prop="username" label="用户名" show-overflow-tooltip :width="colW('username')" />
      <el-table-column v-if="show('email')" column-key="email" prop="email" label="邮箱" show-overflow-tooltip :width="colW('email')" />
      <el-table-column v-if="show('role')" column-key="role" prop="role" label="角色" :width="colW('role',140)">
        <template #default="s">
          {{ tRole(s.row.role) }}
        </template>
      </el-table-column>
      <el-table-column v-if="show('isActive')" column-key="isActive" prop="isActive" label="启用" :width="colW('isActive',120)">
        <template #default="scope">
          <el-switch :model-value="scope.row.isActive" @change="(v)=>toggleActive(scope.row, v)" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="260">
        <template #default="scope">
          <el-button link type="primary" size="small" @click="openEdit(scope.row)">编辑</el-button>
          <el-button link type="primary" size="small" @click="openReset(scope.row)">重置密码</el-button>
        </template>
      </el-table-column>
    </el-table>
    </div>
    <el-empty v-if="!loading && rows.length===0" description="暂无数据">
      <template #extra>
        <div style="color: var(--text-muted); margin-bottom: 6px;">可能是筛选条件导致无结果</div>
        <div style="margin-bottom: 6px; font-size: 12px; color: var(--text-muted);">当前筛选：{{ filterDesc }}</div>
        <el-button type="primary" @click="resetFilters" size="small">清空筛选</el-button>
      </template>
    </el-empty>
    <div class="pager">
      <el-pagination background layout="prev, pager, next, sizes, total" :total="total" :page-size="size" :current-page="page" @current-change="p=>{page=p; load()}" @size-change="s=>{size=s; load()}" />
    </div>

    <el-dialog v-model="editVisible" :title="editForm.id ? '编辑用户' : '新建用户'" width="560px">
      <el-form label-width="100px" :model="editForm">
        <el-form-item label="用户名" v-if="!editForm.id"><el-input v-model="editForm.username" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="editForm.email" /></el-form-item>
        <el-form-item label="姓名"><el-input v-model="editForm.full_name" /></el-form-item>
        <el-form-item label="角色">
          <el-select v-model="editForm.role" style="width: 100%">
            <el-option label="超级管理员" value="super_admin" />
            <el-option label="管理员" value="admin" />
            <el-option label="编辑" value="editor" />
            <el-option label="访客" value="viewer" />
          </el-select>
        </el-form-item>
        <el-form-item label="启用"><el-switch v-model="editForm.is_active" /></el-form-item>
        <el-form-item label="初始密码" v-if="!editForm.id"><el-input v-model="editForm.password" type="password" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="editVisible=false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="saveUser">保存</el-button>
      </template>
    </el-dialog>

    <el-dialog v-model="resetVisible" title="重置密码" width="420px">
      <el-form label-width="100px">
        <el-form-item label="新密码"><el-input v-model="resetPassword" type="password" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="resetVisible=false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="doReset">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted, computed, watch, nextTick } from 'vue';
import http from '../../api/http';
import { ElMessage } from 'element-plus';
import ColumnPicker from '../../components/ColumnPicker.vue';
import { useCrossPageSelection } from '../../composables/useCrossPageSelection';

const loading = ref(false);
const rows = ref<any[]>([]);
const page = ref(1); const size = ref(10); const total = ref(0);
const q = ref<string>(localStorage.getItem('users:q') || '');
const roleFilter = ref<string | undefined>(localStorage.getItem('users:role') || undefined);
const activeFilter = ref<boolean | undefined>(localStorage.getItem('users:active') ? localStorage.getItem('users:active')==='true' : undefined);
function onFilterChange(){ page.value = 1; persistFilters(); load(); }
function persistFilters(){ localStorage.setItem('users:q', q.value||''); localStorage.setItem('users:role', roleFilter.value || ''); localStorage.setItem('users:active', String(activeFilter.value==null? '': activeFilter.value)); }
function resetFilters(){ q.value=''; roleFilter.value=undefined; activeFilter.value=undefined; onFilterChange(); }
const filterDesc = computed(()=>{
  const parts:string[] = [];
  if (q.value) parts.push(`关键词:"${q.value}"`);
  if (roleFilter.value) parts.push(`角色:${tRole(roleFilter.value)}`);
  if (activeFilter.value===true) parts.push('状态:启用');
  if (activeFilter.value===false) parts.push('状态:禁用');
  return parts.length? parts.join(' · ') : '无';
});
const density = ref<'standard'|'compact'>((localStorage.getItem('table:density:adminUsers') as any) || 'standard');
const densityClass = computed(()=> density.value==='compact'? 'density-compact' : 'density-standard');
function setDensity(d:'standard'|'compact'){ density.value = d; localStorage.setItem('table:density:adminUsers', d); }

// 列显示控制
const defaultCols = ['id','username','email','role','isActive'];
const columns = [
  { prop:'id', label:'ID' },
  { prop:'username', label:'用户名' },
  { prop:'email', label:'邮箱' },
  { prop:'role', label:'角色' },
  { prop:'isActive', label:'启用' }
];
const visibleCols = ref<string[]>((localStorage.getItem('table:adminUsers:cols')|| defaultCols.join(',')).split(',').filter(Boolean));
const show = (p:string)=> visibleCols.value.includes(p);
const colArray = computed<string[]>({ get(){ return visibleCols.value; }, set(v: string[]){ visibleCols.value = v; } });
watch(visibleCols, (v)=> localStorage.setItem('table:adminUsers:cols', v.join(',')), { deep: true });

// 列宽记忆
const COLW_KEY = 'table:colwidths:adminUsers';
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
    const params:any = { page: page.value, size: size.value };
    if (q.value) params.q = q.value;
    if (roleFilter.value) params.role = roleFilter.value;
    if (activeFilter.value!=null && activeFilter.value!==undefined) params.active = activeFilter.value;
    const { data } = await http.get('/admin/users', { params });
    rows.value = data.data.content; total.value = data.data.totalElements;
    await nextTick(); selected.syncTableSelection(tableRef.value, rows.value, 'id');
  } catch (e: any) {
    // 简单错误提示，常见为权限不足（403）
    (window as any).ElMessage && (window as any).ElMessage.error(e?.response?.data?.message || '加载用户数据失败');
  } finally { loading.value = false; }
}
onMounted(load);
// 简单防抖搜索：输入停止 400ms 自动触发
let qTimer: any = null;
watch(q, (v)=>{
  if (qTimer) clearTimeout(qTimer);
  qTimer = setTimeout(()=>{ onFilterChange(); }, 400);
});

const editVisible = ref(false); const submitting = ref(false);
const editForm = reactive<any>({ id: null, username: '', email: '', full_name: '', role: 'viewer', is_active: true, password: '' });

function openCreate(){ Object.assign(editForm, { id: null, username: '', email: '', full_name: '', role: 'viewer', is_active: true, password: '' }); editVisible.value=true; }
function openEdit(row: any){ Object.assign(editForm, { ...row, is_active: row.isActive }); editVisible.value=true; }

async function saveUser(){
  submitting.value = true;
  try {
    if (editForm.id){
      const payload = { email: editForm.email, full_name: editForm.full_name, role: editForm.role, is_active: editForm.is_active };
      await http.put(`/admin/users/${editForm.id}`, payload);
    } else {
      const payload = { username: editForm.username, email: editForm.email, full_name: editForm.full_name, role: editForm.role, password: editForm.password };
      await http.post('/admin/users', payload);
    }
    editVisible.value=false; load();
  } finally { submitting.value = false; }
}

async function toggleActive(row: any, val: boolean){
  const prev = row.isActive;
  try {
    await http.put(`/admin/users/${row.id}/status`, null, { params: { active: val } });
    row.isActive = val; // reflect immediately without page reload
    ElMessage.success('已更新');
  } catch (e: any) {
    row.isActive = prev; // revert on failure
    ElMessage.error(e?.response?.data?.message || '更新失败');
  }
}

// Cross-page selection
const tableRef = ref();
const selected = useCrossPageSelection('table:users:selectedIds');
function onSel(list:any[]){
  // update selection set based on current page selection changes
  const idsOnPage = rows.value.map(r=>r.id);
  // clear existing page ids from set, then add back selected
  idsOnPage.forEach((id:number)=> selected.toggle(id, false));
  list.forEach((r:any)=> selected.toggle(r.id, true));
}
async function batchSetActive(active:boolean){
  const ids = selected.ids(); if (!ids.length) return;
  submitting.value = true;
  try{
    for (const id of ids){ await http.put(`/admin/users/${id}/status`, null, { params: { active } }); }
    ElMessage.success('已更新');
    selected.clear(); load();
  } finally { submitting.value = false; }
}

function tRole(r: string){
  switch(r){
    case 'super_admin': return '超级管理员';
    case 'admin': return '管理员';
    case 'editor': return '编辑';
    case 'viewer': return '访客';
    default: return r;
  }
}

const resetVisible = ref(false); const resetPassword = ref(''); let resetUserId: number | null = null;
function openReset(row: any){ resetUserId = row.id; resetPassword.value = ''; resetVisible.value = true; }
async function doReset(){
  if (!resetUserId) return;
  submitting.value = true;
  try {
    await http.put(`/admin/users/${resetUserId}/password`, { newPassword: resetPassword.value });
    resetVisible.value=false; ElMessage.success('密码已重置');
  } finally { submitting.value = false; }
}
</script>

<style scoped>
.filter-bar { margin-bottom: 12px; }
.pager { margin-top: 12px; display: flex; justify-content: flex-end; }
</style>
