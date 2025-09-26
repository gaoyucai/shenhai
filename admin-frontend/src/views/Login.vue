<template>
  <div class="login-page brand-gradient">
    <div class="login-panel glass-card">
      <div class="brand-line">
        <div class="brand-mark" v-if="brand.logoUrl || app.logoUrl">
          <img :src="brand.logoUrl || app.logoUrl" alt="logo" />
        </div>
        <div class="brand-text">
          <div class="title">{{ brand.appName || app.appName }}</div>
          <div class="subtitle">{{ brand.brandSubtitle || app.brandSubtitle }}</div>
        </div>
      </div>
      <div class="welcome">欢迎回来</div>
      <el-form ref="formRef" :model="form" :rules="rules" @keyup.enter="onSubmit" label-position="top" class="login-form">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" size="large" placeholder="输入用户名" />
        </el-form-item>
        <el-form-item label="密码" prop="password">
          <el-input v-model="form.password" size="large" :type="showPwd? 'text':'password'" placeholder="输入密码">
            <template #suffix>
              <el-icon @click="showPwd=!showPwd" style="cursor:pointer"><View v-if="!showPwd" /><Hide v-else /></el-icon>
            </template>
          </el-input>
        </el-form-item>
        <el-form-item label="验证码" v-if="captcha.question" prop="captchaAnswer">
          <div class="captcha-row">
            <div class="q">{{ captcha.question }}</div>
            <el-input v-model.number="form.captchaAnswer" size="large" placeholder="答案" style="flex:1" />
            <el-button link type="primary" @click="loadCaptcha">换一题</el-button>
          </div>
        </el-form-item>
        <el-button type="primary" size="large" class="submit" @click="onSubmit" :loading="loading">进入控制台</el-button>
      </el-form>
    </div>
  </div>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import http from '../api/http';
import { useAuthStore } from '../store/auth';
import { useRoute, useRouter } from 'vue-router';
import { ElMessage } from 'element-plus';
import { appConfig as app } from '../config/app';
import { useBrandStore } from '../store/brand';
import { View, Hide } from '@element-plus/icons-vue';

const formRef = ref();
const form = reactive({ username: '', password: '', captchaId: '', captchaAnswer: undefined as any });
const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }],
  captchaAnswer: [{ type: 'number', message: '请输入验证码答案', trigger: 'blur' }]
};
const showPwd = ref(false);
const captcha = reactive<{ id: string; question: string }>({ id: '', question: '' });
const brand = useBrandStore();
async function loadCaptcha(){
  try { const { data } = await http.get('/captcha'); if (data.success){ captcha.id = data.data.id; captcha.question = data.data.question; form.captchaId = captcha.id; } }
  catch{}
}
loadCaptcha();
const loading = ref(false);
const auth = useAuthStore();
const route = useRoute();
const router = useRouter();

async function onSubmit(){
  if (!form.username || !form.password) return;
  loading.value = true;
  try {
    await (formRef.value as any).validate();
    const { data } = await http.post('/admin/login', form);
    if (data.success){
      const token = data.data.token; const user = data.data.user;
      auth.setAuth(token, user);
      const redirect = (route.query.redirect as string) || '/';
      router.replace(redirect);
    } else {
      ElMessage.error(data.message || '登录失败');
    }
  } catch (e: any){
    ElMessage.error(e?.response?.data?.message || '登录失败');
  } finally { loading.value = false; }
}
</script>

<style scoped>
.login-page { min-height: 100vh; display: grid; place-items: center; padding: 40px 16px; }
.login-panel { width: min(100%, 420px); max-width: 420px; padding: 28px; }
.brand-line { display: flex; align-items: center; gap: 12px; margin-bottom: 12px; }
.brand-mark img { height: 28px; width: auto; }
.brand-text .title { font-weight: 700; font-size: 18px; }
.brand-text .subtitle { color: var(--text-muted); font-size: 12px; margin-top: 2px; }
.welcome { font-size: 24px; font-weight: 700; margin: 12px 0 8px; }
.login-form { margin-top: 8px; }
.submit { width: 100%; margin-top: 4px; }
.captcha-row{ display: flex; align-items: center; gap: 8px; }
.captcha-row .q{ min-width: 120px; color: var(--text-muted); }

@media (max-width: 640px) {
  .login-page { padding: 32px 12px; }
  .login-panel { padding: 24px 20px; border-radius: 20px; }
  .brand-line { flex-direction: column; align-items: flex-start; gap: 8px; }
  .brand-text .title { font-size: 16px; }
  .welcome { font-size: 22px; }
  .captcha-row { flex-direction: column; align-items: stretch; gap: 6px; }
  .captcha-row .q { min-width: unset; }
}
</style>
