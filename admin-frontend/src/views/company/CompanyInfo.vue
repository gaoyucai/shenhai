<template>
  <div>
    <div class="filter-bar">
      <div class="filter-group">
        <el-button type="primary" @click="openEdit()" round size="small">新建信息</el-button>
      </div>
    </div>
    <el-table :data="rows" size="small" v-loading="loading" style="width: 100%">
      <el-table-column prop="id" label="ID" width="70" />
      <el-table-column label="信息类型">
        <template #default="scope">
          {{ resolveTypeLabel(scope.row.section) }}
        </template>
      </el-table-column>
      <el-table-column prop="displayName" label="显示名称" />
      <el-table-column label="语言" width="100">
        <template #default="scope">
          {{ resolveLangLabel(scope.row.lang) }}
        </template>
      </el-table-column>
      <el-table-column label="平台" width="120">
        <template #default="scope">
          {{ resolvePlatformLabel(scope.row.platform) }}
        </template>
      </el-table-column>
      <el-table-column prop="title" label="标题" />
      <el-table-column prop="sort_order" label="排序" width="100" />
      <el-table-column prop="is_active" label="启用" width="100" />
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

    <el-dialog v-model="visible" :title="form.id? '编辑信息':'新建信息'" width="820px">
      <el-form :model="form" label-width="120px">
        <el-form-item label="信息类型">
          <el-select v-model="form.section" placeholder="选择信息类型" @change="onSectionChange">
            <el-option v-for="opt in typeOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="显示名称"><el-input v-model="form.displayName" placeholder="例如：公司名称" /></el-form-item>
        <el-form-item label="语言">
          <el-select v-model="form.lang" placeholder="选择语言">
            <el-option v-for="opt in langOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="平台">
          <el-select v-model="form.platform" placeholder="选择展示平台">
            <el-option v-for="opt in platformOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
        </el-form-item>
        <el-form-item label="标题"><el-input v-model="form.title" /></el-form-item>
        <el-form-item label="内容"><el-input type="textarea" :rows="6" v-model="form.content" /></el-form-item>
        <el-form-item label="附加JSON"><el-input type="textarea" :rows="4" v-model="form.additional_data" placeholder='{"key":"value"}' /></el-form-item>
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

const rows = ref<any[]>([]); const loading = ref(false);
const page = ref(1); const size = ref(10); const total = ref(0);

const typeOptions = [
  { value: 'company_name', label: '公司名称' },
  { value: 'about', label: '关于我们' },
  { value: 'history', label: '发展历程' },
  { value: 'values', label: '企业价值观' },
  { value: 'seo_title', label: 'SEO 标题' },
  { value: 'seo_description', label: 'SEO 描述' },
  { value: 'contact_address', label: '联系地址' },
  { value: 'contact_phone', label: '联系电话' },
  { value: 'contact_email', label: '联系邮箱' },
  { value: 'contact_hours', label: '工作时间' },
  { value: 'contact_social_title', label: '社交区域标题' },
  { value: 'contact_social_links', label: '社交媒体链接' },
  { value: 'custom', label: '自定义' }
];

const langOptions = [
  { value: 'zh', label: '中文' },
  { value: 'en', label: '英文' },
  { value: 'ja', label: '日文' },
  { value: 'de', label: '德文' }
];

const platformOptions = [
  { value: 'website', label: '官网' },
  { value: 'admin', label: '后台' },
  { value: 'app', label: '移动端' }
];

async function load(){
  loading.value = true;
  try{
    const { data } = await http.get('/admin/company/info', { params: { page: page.value, size: size.value } });
    rows.value = data.data.content; total.value = data.data.totalElements;
  } catch (e: any) {
    (window as any).ElMessage && (window as any).ElMessage.error(e?.response?.data?.message || '加载公司信息失败');
  } finally { loading.value = false; }
}
onMounted(load);

const visible = ref(false); const submitting = ref(false);
const form = reactive<any>({ id:null, section:'company_name', displayName:'公司名称', lang:'zh', platform:'website', title:'', content:'', additional_data:'', sort_order:0, is_active:true });

function defaultForm(){
  const firstType = typeOptions[0];
  Object.assign(form, {
    id: null,
    section: firstType.value,
    displayName: firstType.label,
    lang: 'zh',
    platform: 'website',
    title: '',
    content: '',
    additional_data: '',
    sort_order: 0,
    is_active: true
  });
}

function openEdit(row?: any){
  if(row){
    form.id = row.id;
    form.section = row.section;
    form.displayName = row.displayName || resolveTypeLabel(row.section);
    form.lang = row.lang || 'zh';
    form.platform = row.platform || 'website';
    form.title = row.title;
    form.content = row.content;
    form.additional_data = row.additional_data;
    form.sort_order = row.sort_order;
    form.is_active = row.is_active;
  } else {
    defaultForm();
  }
  visible.value=true;
}

function onSectionChange(value:string){
  const hit = typeOptions.find(opt => opt.value === value);
  if (hit && (!form.displayName || form.displayName === '' || typeOptions.some(opt => opt.label === form.displayName))) {
    form.displayName = hit.label;
  }
  if (value === 'contact_social_links' && (!form.additional_data || form.additional_data.trim() === '')) {
    form.additional_data = JSON.stringify([
      { "label": "Instagram", "url": "https://instagram.com/yourbrand", "icon": "instagram" },
      { "label": "Twitter", "url": "https://twitter.com/yourbrand", "icon": "twitter" }
    ], null, 2);
  }
}

function resolveTypeLabel(section:string){
  const hit = typeOptions.find(opt => opt.value === section);
  return hit ? hit.label : section;
}

function resolveLangLabel(lang:string){
  const hit = langOptions.find(opt => opt.value === lang);
  return hit ? hit.label : lang;
}

function resolvePlatformLabel(pf:string){
  const hit = platformOptions.find(opt => opt.value === pf);
  return hit ? hit.label : (pf || '官网');
}

async function save(){
  submitting.value=true;
  try{
    const payload = { ...form };
    if(!payload.displayName || payload.displayName.trim()===''){
      payload.displayName = resolveTypeLabel(payload.section);
    }
    if(payload.id) await http.put(`/admin/company/info/${payload.id}`, payload);
    else await http.post('/admin/company/info', payload);
    visible.value=false;
    load();
  } finally { submitting.value=false; }
}
async function remove(row:any){ await http.delete(`/admin/company/info/${row.id}`); load(); }
</script>

<style scoped>
.toolbar { margin-bottom: 12px; }
.pager { margin-top: 12px; display: flex; justify-content: flex-end; }
</style>
