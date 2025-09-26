<template>
  <div class="profile-wrap">
    <el-row :gutter="16">
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <div class="card-title">个人资料</div>
          </template>
          <el-form label-width="100px" :model="form">
            <el-form-item label="用户名">
              <el-input v-model="form.username" disabled />
            </el-form-item>
            <el-form-item label="角色">
              <el-tag type="info">{{ form.role }}</el-tag>
            </el-form-item>
            <el-form-item label="姓名">
              <el-input v-model="form.full_name" placeholder="请输入姓名" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="form.email" placeholder="请输入邮箱" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="saving" @click="saveProfile">保存资料</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
      <el-col :span="12">
        <el-card shadow="never">
          <template #header>
            <div class="card-title">修改密码</div>
          </template>
          <el-form label-width="100px" :model="pwd">
            <el-form-item label="原密码">
              <el-input v-model="pwd.oldPassword" type="password" />
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="pwd.newPassword" type="password" />
            </el-form-item>
            <el-form-item>
              <el-button type="primary" :loading="pwdSaving" @click="changePassword">更新密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<script setup lang="ts">
import { reactive, onMounted, ref } from 'vue';
import http from '../../api/http';
import { ElMessage } from 'element-plus';
import { useAuthStore } from '../../store/auth';

const form = reactive<any>({ id: null, username: '', email: '', role: '', full_name: '' });
const saving = ref(false);
const pwd = reactive({ oldPassword: '', newPassword: '' });
const pwdSaving = ref(false);
const auth = useAuthStore();

async function load(){
  const { data } = await http.get('/admin/profile');
  if (data.success && data.data){ Object.assign(form, data.data); }
}
onMounted(load);

async function saveProfile(){
  saving.value = true;
  try {
    const payload = { email: form.email, full_name: form.full_name };
    const { data } = await http.put('/admin/profile', payload);
    if (data.success){
      ElMessage.success('已保存');
      auth.setAuth(auth.token, { ...auth.user, email: form.email, full_name: form.full_name } as any);
    } else { ElMessage.error(data.message || '保存失败'); }
  } finally { saving.value = false; }
}

async function changePassword(){
  if (!pwd.oldPassword || !pwd.newPassword){ ElMessage.warning('请填写完整'); return; }
  pwdSaving.value = true;
  try {
    const { data } = await http.post('/admin/change-password', pwd);
    if (data.success){ ElMessage.success('密码已更新'); pwd.oldPassword=''; pwd.newPassword=''; }
    else { ElMessage.error(data.message || '更新失败'); }
  } finally { pwdSaving.value = false; }
}
</script>

<style scoped>
.profile-wrap { padding: 4px; }
.card-title { font-weight: 600; }
</style>

