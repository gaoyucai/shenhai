<template>
  <div>
    <div class="filter-bar">
      <div class="filter-group">
        <el-button type="primary" @click="openEdit()" round size="small">新增成员</el-button>
      </div>
    </div>
    <el-table :data="rows" size="small" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column prop="name" label="姓名" />
      <el-table-column prop="position" label="职位" />
      <el-table-column prop="email" label="邮箱" />
      <el-table-column prop="sort_order" label="排序" width="100" />
      <el-table-column label="操作" width="220">
        <template #default="s">
          <el-button link type="primary" size="small" @click="openEdit(s.row)">编辑</el-button>
          <el-popconfirm title="确定删除？" @confirm="remove(s.row)">
            <template #reference>
              <el-button link type="danger" size="small">删除</el-button>
            </template>
          </el-popconfirm>
        </template>
      </el-table-column>
    </el-table>
    <div class="pager">
      <el-pagination background layout="prev, pager, next, sizes, total" :total="total" :page-size="size" :current-page="page" @current-change="p=>{page=p; load()}" @size-change="s=>{size=s; load()}" />
    </div>

    <el-dialog v-model="visible" :title="form.id? '编辑成员':'新增成员'" width="780px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="姓名"><el-input v-model="form.name" /></el-form-item>
        <el-form-item label="职位"><el-input v-model="form.position" /></el-form-item>
        <el-form-item label="邮箱"><el-input v-model="form.email" /></el-form-item>
        <el-form-item label="头像"><UploadImage v-model="form.avatar_url" /></el-form-item>
        <el-form-item label="LinkedIn 链接"><el-input v-model="form.linkedin_url" placeholder="https://www.linkedin.com/in/..." /></el-form-item>
        <el-form-item label="简介"><el-input type="textarea" :rows="4" v-model="form.bio" /></el-form-item>
        <el-form-item label="排序"><el-input-number v-model="form.sort_order" :min="0" /></el-form-item>
        <el-form-item label="启用"><el-switch v-model="form.is_active" /></el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="visible=false">取消</el-button>
        <el-button type="primary" :loading="submitting" @click="save">保存</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import http from '../../api/http';
import UploadImage from '../../components/UploadImage.vue';

const rows = ref<any[]>([]); const loading = ref(false);
const page = ref(1); const size = ref(10); const total = ref(0);

async function load(){
  loading.value = true;
  try {
    const { data } = await http.get('/admin/company/team', { params: { page: page.value, size: size.value } });
    rows.value = data.data.content; total.value = data.data.totalElements;
  } catch (e: any){
    (window as any).ElMessage && (window as any).ElMessage.error(e?.response?.data?.message || '加载团队成员失败');
  } finally { loading.value = false; }
}
onMounted(load);

const visible = ref(false); const submitting = ref(false);
const form = reactive<any>({ id:null, name:'', position:'', email:'', avatar_url:'', linkedin_url:'', bio:'', sort_order:0, is_active:true });
function openEdit(row?: any){ if(row) Object.assign(form, row); else Object.assign(form, { id:null, name:'', position:'', email:'', avatar_url:'', linkedin_url:'', bio:'', sort_order:0, is_active:true }); visible.value=true; }
async function save(){ submitting.value=true; try{ if(form.id) await http.put(`/admin/company/team/${form.id}`, form); else await http.post('/admin/company/team', form); visible.value=false; load(); } finally { submitting.value=false; } }
async function remove(row:any){ await http.delete(`/admin/company/team/${row.id}`); load(); }
</script>

<style scoped>
.toolbar { margin-bottom: 12px; }
.pager { margin-top: 12px; display: flex; justify-content: flex-end; }
</style>
