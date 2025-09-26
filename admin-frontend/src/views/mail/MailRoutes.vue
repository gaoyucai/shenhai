<template>
  <div class="table-page">
    <div class="filter-bar">
      <el-button type="primary" size="small" @click="addRow" aria-label="添加路由" title="添加路由">添加</el-button>
      <el-select v-model="filters.region" placeholder="全部大区" clearable style="width: 140px; margin-left:8px" aria-label="筛选大区" title="筛选大区">
        <el-option label="中国大区" value="china" />
        <el-option label="美国大区" value="us" />
        <el-option label="德国大区" value="germany" />
        <el-option label="日本大区" value="japan" />
      </el-select>
      <el-select v-model="filters.active" placeholder="启用状态" clearable style="width: 120px; margin-left:8px" aria-label="筛选启用状态" title="筛选启用状态">
        <el-option label="启用" :value="true" />
        <el-option label="禁用" :value="false" />
      </el-select>
      <el-button size="small" style="margin-left:8px" @click="onSearch" aria-label="查询" title="查询">查询</el-button>
      <el-button size="small" @click="onReset" aria-label="重置" title="重置">重置</el-button>
    </div>
    <el-table :data="rows" size="small" style="width:100%" row-key="id">
      <el-table-column type="index" label="序号" width="80" />
      <el-table-column prop="region" label="大区名称">
        <template #default="s">
          <template v-if="s.row.editing">
            <el-select v-model="s.row.region" placeholder="选择区域" aria-label="大区名称" title="选择大区" style="width: 160px">
              <el-option label="中国大区" value="china" />
              <el-option label="美国大区" value="us" />
              <el-option label="德国大区" value="germany" />
              <el-option label="日本大区" value="japan" />
            </el-select>
          </template>
          <template v-else>{{ regionName(s.row.region) }}</template>
        </template>
      </el-table-column>
      <el-table-column prop="owner" label="负责人">
        <template #default="s">
          <template v-if="s.row.editing">
            <el-input v-model="s.row.owner" placeholder="如：王经理" aria-label="负责人" title="负责人" style="width: 180px" />
          </template>
          <template v-else>{{ s.row.owner || '-' }}</template>
        </template>
      </el-table-column>
      <el-table-column prop="toEmails" label="邮箱">
        <template #default="s">
          <template v-if="s.row.editing">
            <el-input type="textarea" v-model="s.row.toEmails" placeholder="支持“姓名 <email@domain.com>”，多个用逗号分隔" aria-label="邮箱" title="邮箱（支持姓名 <邮箱>，多个用逗号）" rows="2" />
          </template>
          <template v-else>
            <div v-for="addr in splitEmails(s.row.toEmails)" :key="addr">{{ addr }}</div>
          </template>
        </template>
      </el-table-column>
      <el-table-column prop="ccEmails" label="抄送人">
        <template #default="s">
          <template v-if="s.row.editing">
            <el-input type="textarea" v-model="s.row.ccEmails" placeholder="可选：‘姓名 <email@domain.com>’，多个用逗号分隔" aria-label="抄送人" title="抄送人（可选，支持多个）" rows="2" />
          </template>
          <template v-else>
            <div v-if="splitEmails(s.row.ccEmails).length===0" class="text-gray-400">-</div>
            <div v-else v-for="addr in splitEmails(s.row.ccEmails)" :key="addr">{{ addr }}</div>
          </template>
        </template>
      </el-table-column>
      <el-table-column prop="isActive" label="启用" width="100">
        <template #default="s">
          <el-switch v-model="s.row.isActive" @change="onToggleActive(s.row)" :disabled="!s.row.id" aria-label="启用开关" title="切换启用状态" />
        </template>
      </el-table-column>
      <el-table-column label="操作" width="300">
        <template #default="s">
          <template v-if="s.row.editing">
            <el-button type="primary" link size="small" @click="saveRow(s.row)">保存</el-button>
            <el-button link size="small" @click="cancelRow(s.row)">取消</el-button>
          </template>
          <template v-else>
            <el-button link type="primary" size="small" @click="editRow(s.row)">编辑</el-button>
            <el-popconfirm title="确定删除？" @confirm="remove(s.row)">
              <template #reference>
                <el-button link type="danger" size="small">删除</el-button>
              </template>
            </el-popconfirm>
            <el-tooltip content="收件人支持‘姓名 <邮箱>’，多个用逗号分隔" placement="top">
              <el-icon style="margin-left:8px" aria-label="收件人格式说明" title="收件人格式说明"><i class="el-icon-info"></i></el-icon>
            </el-tooltip>
          </template>
        </template>
      </el-table-column>
    </el-table>
  </div>
  
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import http from '../../api/http'

const rows = ref<any[]>([])
const submitting = ref(false)
const filters = reactive<{ region?: string | null; active?: boolean | null }>({ region: null, active: null })

async function load(){
  try{
    const params:any = { page: 1, size: 200, sortBy: 'id', order: 'asc' }
    if (filters.region) params.region = filters.region
    
    if (typeof filters.active === 'boolean') params.active = filters.active
    const { data } = await http.get('/admin/mail/routes', { params })
    rows.value = (data?.data?.content || []).map((r:any)=> ({ ...r, editing:false }))
  } catch(e:any){ try{ (window as any).ElMessage.error(e?.response?.data?.message || '加载失败'); }catch{} }
}
function addRow(){ rows.value.unshift({ id:null, region:'', owner:'', toEmails:'', ccEmails:'', isActive:true, description:'', editing:true, isNew:true }) }
function editRow(row:any){ row._backup = { ...row }; row.editing = true }
function cancelRow(row:any){ if (row.isNew){ rows.value = rows.value.filter((r:any)=> r!==row) } else { Object.assign(row, row._backup||{}); row.editing=false; delete row._backup } }
async function saveRow(row:any){
  if (!row.region){ try{ (window as any).ElMessage.error('请选择大区'); }catch{} return }
  if (!row.toEmails || String(row.toEmails).trim()===''){ try{ (window as any).ElMessage.error('请输入邮箱'); }catch{} return }
  submitting.value = true
  try{
    const payload:any = { region: row.region, owner: row.owner, to_emails: row.toEmails, cc_emails: row.ccEmails, is_active: row.isActive, description: row.description }
    if (row.id){ await http.put(`/admin/mail/routes/${row.id}`, payload) } else { await http.post('/admin/mail/routes', payload) }
    await load(); try{ (window as any).ElMessage.success('已保存'); }catch{}
  } catch(e:any){ try{ (window as any).ElMessage.error(e?.response?.data?.message || '保存失败'); }catch{} } finally { submitting.value=false }
}
async function remove(row:any){ try{ await http.delete(`/admin/mail/routes/${row.id}`); rows.value = rows.value.filter((r:any)=> r.id!==row.id) } catch(e:any){ try{ (window as any).ElMessage.error(e?.response?.data?.message || '删除失败'); }catch{} } }
async function onToggleActive(row:any){ if (!row.id) return; try{ await http.put(`/admin/mail/routes/${row.id}`, { region: row.region, owner: row.owner, to_emails: row.toEmails, cc_emails: row.ccEmails, is_active: row.isActive, description: row.description }) } catch(e:any){ try{ (window as any).ElMessage.error('更新失败'); }catch{} } }
function regionName(key:string){ return key==='china'?'中国大区': key==='us'?'美国大区': key==='germany'?'德国大区': key==='japan'?'日本大区': key }
function splitEmails(s?:string){ if(!s) return []; return s.split(',').map(x=>x.trim()).filter(Boolean) }
function onSearch(){ load() }
function onReset(){ filters.region=null; filters.active=null; load() }

onMounted(load)
</script>

<style scoped>
.table-page { padding: 8px; }
</style>


