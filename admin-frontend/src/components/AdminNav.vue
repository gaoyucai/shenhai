<template>
  <div class="admin-nav">
    <div class="logo">
      <img v-if="logo" :src="logo" alt="logo" />
      <span v-else>{{ appName }}</span>
    </div>
    <el-menu
      :default-active="route.path"
      router
      class="menu"
      background-color="#0f172a"
      text-color="#a3b2c7"
      active-text-color="#ffffff"
    >
      <el-menu-item index="/">
        <el-icon><HomeFilled /></el-icon>
        <span>仪表盘</span>
      </el-menu-item>
      <el-menu-item index="/categories">
        <el-icon><MenuIcon /></el-icon>
        <span>类目管理</span>
      </el-menu-item>
      <el-menu-item index="/solutions">
        <el-icon><Collection /></el-icon>
        <span>解决方案</span>
      </el-menu-item>
      <el-menu-item index="/products">
        <el-icon><MenuIcon /></el-icon>
        <span>产品管理</span>
      </el-menu-item>
      <el-sub-menu index="/company">
        <template #title>
          <el-icon><MenuIcon /></el-icon>
          <span>公司信息</span>
        </template>
        <el-menu-item index="/company/info">信息配置</el-menu-item>
        <el-menu-item index="/company/team">团队成员</el-menu-item>
      </el-sub-menu>
      <el-sub-menu index="/i18n">
        <template #title>
          <el-icon><MenuIcon /></el-icon>
          <span>国际化</span>
        </template>
        <el-menu-item index="/i18n/statics">静态文案</el-menu-item>
      </el-sub-menu>
      <el-menu-item v-if="isAdminOrAbove" index="/home/config">
        <el-icon><MenuIcon /></el-icon>
        <span>首页配置</span>
      </el-menu-item>
      <el-sub-menu v-if="isAdminOrAbove" index="/users">
        <template #title>
          <el-icon><User /></el-icon>
          <span>用户管理</span>
        </template>
        <el-menu-item index="/users/admin">管理员用户</el-menu-item>
      </el-sub-menu>
      <el-menu-item v-if="isAdminOrAbove" index="/mail/routes">
        <el-icon><MenuIcon /></el-icon>
        <span>邮件路由</span>
      </el-menu-item>
    </el-menu>
  </div>
</template>

<script setup lang="ts">
import { computed, toRefs } from 'vue';
import { useRoute } from 'vue-router';
import { HomeFilled, Menu as MenuIcon, Collection, User } from '@element-plus/icons-vue';

const props = defineProps<{
  logo?: string | null;
  appName: string;
  isAdminOrAbove: boolean;
}>();

const { appName, isAdminOrAbove } = toRefs(props);
const logo = computed(() => props.logo || '');
const route = useRoute();
</script>

<style scoped>
.admin-nav {
  display: flex;
  flex-direction: column;
  height: 100%;
  background: #0b1220;
  color: #cbd5e1;
}
.logo {
  height: 60px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-weight: 700;
  color: #fff;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
  padding: 0 12px;
}
.logo img {
  max-height: 24px;
  width: auto;
}
.menu {
  flex: 1;
  border-right: none;
}
.menu :deep(.el-sub-menu__title),
.menu :deep(.el-menu-item) {
  transition: background-color 0.2s ease;
}
.menu :deep(.el-menu-item:hover),
.menu :deep(.el-sub-menu__title:hover) {
  background: rgba(255, 255, 255, 0.04);
}
</style>
