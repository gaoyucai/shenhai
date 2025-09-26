<template>
  <el-container class="layout" :class="{ 'layout-mobile': isMobile }">
    <el-aside v-if="!isMobile" width="220px" class="aside">
      <AdminNav :logo="logoUrl" :app-name="appTitle" :is-admin-or-above="isAdminOrAbove" />
    </el-aside>
    <el-container>
      <el-header class="header glass-card">
        <el-button
          v-if="isMobile"
          text
          class="menu-trigger"
          @click="drawerOpen = true"
          aria-label="展开导航"
          title="展开导航"
        >
          <el-icon><MenuIcon /></el-icon>
        </el-button>
        <div class="title">{{ appTitle }}</div>
        <div class="grow" />
        <div class="header-actions">
          <ClockWeather v-if="isAdminOrAbove" class="desktop-only" />
          <el-dropdown v-if="isAdminOrAbove" class="desktop-only">
            <span class="el-dropdown-link">
              <el-icon><Plus /></el-icon> 快速创建
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="quickCreate('products')">新建产品</el-dropdown-item>
                <el-dropdown-item @click="quickCreate('categories')">新建类目</el-dropdown-item>
                <el-dropdown-item @click="quickCreate('solutions')">新建方案</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
          <el-badge :value="notify.items.length" :hidden="notify.items.length===0" class="ml8">
            <el-button text @click="notify.open = true" aria-label="打开通知" title="打开通知">
              <el-icon><Bell /></el-icon>
            </el-button>
          </el-badge>
          <el-button text @click="toggleTheme" class="theme-toggle">{{ themeLabel }}</el-button>
          <el-dropdown>
            <span class="el-dropdown-link">
              {{ auth.user?.username }}<el-icon class="el-icon--right"><ArrowDown /></el-icon>
            </span>
            <template #dropdown>
              <el-dropdown-menu>
                <el-dropdown-item @click="toProfile">个人中心</el-dropdown-item>
                <el-dropdown-item @click="logout">退出登录</el-dropdown-item>
              </el-dropdown-menu>
            </template>
          </el-dropdown>
        </div>
      </el-header>
      <el-main>
        <Breadcrumbs />
        <router-view />
      </el-main>
      <CommandPalette v-model="cmdOpen" />
      <el-drawer
        v-if="isMobile"
        v-model="drawerOpen"
        direction="ltr"
        size="260px"
        :with-header="false"
        :append-to-body="true"
        class="mobile-nav-drawer"
      >
        <AdminNav :logo="logoUrl" :app-name="appTitle" :is-admin-or-above="isAdminOrAbove" />
      </el-drawer>
      <el-drawer v-model="notify.open" title="通知中心" size="30%">
        <div v-if="!notify.items.length" style="color: var(--text-muted)">暂无通知</div>
        <el-timeline v-else>
          <el-timeline-item v-for="n in notify.items" :key="n.id" :type="n.type==='error'?'danger':n.type" :timestamp="new Date(n.time).toLocaleString()">
            <div style="display:flex; justify-content: space-between; align-items:center; gap:8px;">
              <div>
                <div style="font-weight:600;">{{ n.title }}</div>
                <div v-if="n.message" style="color: var(--text-muted)">{{ n.message }}</div>
              </div>
              <el-button text size="small" @click="notify.remove(n.id)">清除</el-button>
            </div>
          </el-timeline-item>
        </el-timeline>
        <template #footer>
          <el-button @click="notify.clear()" :disabled="!notify.items.length">清空全部</el-button>
        </template>
      </el-drawer>
    </el-container>
  </el-container>
</template>

<script setup lang="ts">
import { useAuthStore } from '../store/auth';
import { ArrowDown, Plus, Bell, Menu as MenuIcon } from '@element-plus/icons-vue';
import { useRouter, useRoute } from 'vue-router';
import { appConfig as app } from '../config/app';
import { useBrandStore } from '../store/brand';
import { computed, ref, watch } from 'vue';
import Breadcrumbs from '../components/Breadcrumbs.vue';
import { useUIStore } from '../store/ui';
import { useNotifyStore } from '../store/notify';
import CommandPalette from '../components/CommandPalette.vue';
import ClockWeather from '../components/ClockWeather.vue';
import AdminNav from '../components/AdminNav.vue';
import { useResponsive } from '../composables/useResponsive';

const auth = useAuthStore();
const router = useRouter();
const route = useRoute();
const brand = useBrandStore();
const ui = useUIStore();
const notify = useNotifyStore();

function logout(){ auth.logout(); location.href = '/login'; }
function toProfile(){ router.push('/profile'); }
function quickCreate(path: string){ router.push({ path: '/' + path, query: { create: '1' } }); }

const isAdminOrAbove = computed(()=> auth.user?.role === 'admin' || auth.user?.role === 'super_admin');
const themeLabel = computed(()=> ui.theme === 'dark' ? '浅色' : '深色');
function toggleTheme(){ ui.toggleTheme(); }
const cmdOpen = ref(false);
const { isMobile } = useResponsive(1024);
const drawerOpen = ref(false);
const logoUrl = computed(()=> brand.logoUrl || app.logoUrl);
const appTitle = computed(()=> brand.appName || app.appName);

watch(isMobile, (mobile)=>{ if (!mobile) drawerOpen.value = false; });

watch(() => route.fullPath, () => {
  notify.open = false;
  cmdOpen.value = false;
  if (isMobile.value) drawerOpen.value = false;
});
</script>

<style scoped>
.layout { height: 100vh; }
.aside { background: #0b1220; color: #cbd5e1; border-right: 1px solid var(--border-subtle); }
.header { display: flex; align-items: center; backdrop-filter: blur(8px); -webkit-backdrop-filter: blur(8px); border-bottom: 1px solid var(--border-subtle); background: rgba(255,255,255,0.04); color: var(--text-main); gap: 12px; }
.title { font-weight: 600; font-size: 18px; }
.grow { flex: 1; }
.header-actions { display: flex; align-items: center; gap: 12px; flex-wrap: wrap; justify-content: flex-end; }
.menu-trigger { display: inline-flex; align-items: center; justify-content: center; margin-right: 4px; }
.theme-toggle { margin-left: 12px; }
.layout-mobile .header { align-items: flex-start; padding: 12px; }
.layout-mobile .title { font-size: 16px; }
.layout-mobile .header-actions { width: 100%; margin-top: 6px; justify-content: flex-end; }
.mobile-nav-drawer :deep(.el-drawer__body) { padding: 0; background: #0b1220; color: #cbd5e1; display: flex; }
.mobile-nav-drawer :deep(.el-drawer__body > *) { flex: 1; }
</style>

