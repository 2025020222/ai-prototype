<script setup lang="ts">
import { ref, computed } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { adminAuthState, clearLogin } from '@/stores/adminAuth'

const router = useRouter()
const route = useRoute()

/** 是否为登录页（独立布局，不显示侧边栏） */
const isLoginPage = computed(() => route.path === '/login')

const menuItems = [
  { path: '/products', icon: '📦', label: '商品管理' },
  { path: '/categories', icon: '📂', label: '分类管理' },
  { path: '/orders', icon: '📋', label: '订单管理' },
  { path: '/account', icon: '🔐', label: '修改密码' },
]

const activeMenu = computed(() => route.path)

const currentMenu = computed(() => menuItems.find(m => m.path === activeMenu.value))

function navigateTo(path: string) {
  router.push(path)
}

/** 退出登录 */
function handleLogout() {
  clearLogin()
  router.replace('/login')
}
</script>

<template>
  <!-- 登录页：独立全屏布局 -->
  <router-view v-if="isLoginPage" />

  <!-- 管理页：侧边栏 + 内容 -->
  <div v-else class="admin-layout">
    <!-- 左侧导航 -->
    <aside class="sidebar">
      <div class="sidebar-brand">
        <span class="brand-icon">🍃</span>
        <div>
          <div class="brand-title">邻鲜优选</div>
          <div class="brand-version">后台管理 V4.0</div>
        </div>
      </div>

      <nav class="sidebar-nav">
        <div
          v-for="item in menuItems"
          :key="item.path"
          class="nav-item"
          :class="{ active: activeMenu === item.path }"
          @click="navigateTo(item.path)"
        >
          <span class="nav-icon">{{ item.icon }}</span>
          <span class="nav-label">{{ item.label }}</span>
        </div>
      </nav>

      <div class="sidebar-footer">
        <div class="user-info">
          <span class="user-avatar">{{ adminAuthState.adminInfo?.nickname?.charAt(0) || '管' }}</span>
          <span class="user-name">{{ adminAuthState.adminInfo?.nickname || '管理员' }} · 管理员</span>
        </div>
        <button class="btn-logout" @click="handleLogout">退出</button>
      </div>
    </aside>

    <!-- 右侧内容 -->
    <div class="main-area">
      <header class="topbar">
        <div class="topbar-breadcrumb">
          <span class="bread-sep">{{ currentMenu?.icon || '📦' }}</span>
          <span>{{ currentMenu?.label || '商品管理' }}</span>
        </div>
      </header>
      <main class="main-content">
        <router-view />
      </main>
    </div>
  </div>
</template>

<style>
/* ============ CSS Variables & Reset ============ */
:root {
  --bg: #f0f5f8;
  --white: #ffffff;
  --text: #1d2b3a;
  --text2: #5c7b9a;
  --text3: #9ab2c7;
  --primary: #2e8b57;
  --primary-light: #e8f5e9;
  --danger: #e84545;
  --danger-light: #fff0f0;
  --warning: #f0a020;
  --border: #e4ecf3;
  --radius: 8px;
  --shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
}

* { margin: 0; padding: 0; box-sizing: border-box; }

body {
  font-family: "Inter", -apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC",
    "Hiragino Sans GB", "Microsoft YaHei", sans-serif;
  background: var(--bg);
  color: var(--text);
  -webkit-font-smoothing: antialiased;
}

/* ============ Layout ============ */
.admin-layout {
  display: flex;
  min-height: 100vh;
}

.sidebar {
  width: 220px;
  background: linear-gradient(180deg, #1b3a2d 0%, #1f4436 100%);
  color: #e0ece4;
  display: flex;
  flex-direction: column;
  flex-shrink: 0;
}

.sidebar-brand {
  padding: 24px 20px 20px;
  display: flex;
  align-items: center;
  gap: 10px;
  border-bottom: 1px solid rgba(255, 255, 255, 0.08);
}

.brand-icon { font-size: 26px; }
.brand-title { font-size: 16px; font-weight: 700; color: #fff; }
.brand-version { font-size: 11px; color: rgba(255, 255, 255, 0.45); margin-top: 2px; }

.sidebar-nav {
  flex: 1;
  padding: 12px 10px;
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.nav-item {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 11px 14px;
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  font-size: 14px;
  color: rgba(255, 255, 255, 0.75);
  position: relative;
}

.nav-item:hover { background: rgba(255, 255, 255, 0.08); color: #fff; }
.nav-item.active {
  background: var(--primary);
  color: #fff;
  font-weight: 600;
}
.nav-item.disabled {
  opacity: 0.4;
  cursor: not-allowed;
}
.nav-item.disabled:hover { background: transparent; color: rgba(255, 255, 255, 0.75); }

.nav-icon { font-size: 16px; }
.nav-badge {
  margin-left: auto;
  font-size: 10px;
  background: rgba(255, 255, 255, 0.15);
  padding: 1px 6px;
  border-radius: 4px;
  color: rgba(255, 255, 255, 0.5);
}

.sidebar-footer {
  padding: 16px 20px;
  border-top: 1px solid rgba(255, 255, 255, 0.08);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.user-info {
  display: flex;
  align-items: center;
  gap: 10px;
  min-width: 0;
}

.btn-logout {
  background: rgba(255, 255, 255, 0.1);
  color: rgba(255, 255, 255, 0.7);
  border: 1px solid rgba(255, 255, 255, 0.15);
  border-radius: 6px;
  padding: 5px 12px;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.2s;
  white-space: nowrap;
  flex-shrink: 0;
}

.btn-logout:hover {
  background: rgba(255, 255, 255, 0.2);
  color: #fff;
}

.user-avatar {
  width: 34px;
  height: 34px;
  border-radius: 50%;
  background: var(--primary);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 14px;
  font-weight: 600;
}

.user-name { font-size: 13px; color: rgba(255, 255, 255, 0.7); }

/* ============ Main Area ============ */
.main-area {
  flex: 1;
  display: flex;
  flex-direction: column;
  min-width: 0;
}

.topbar {
  height: 52px;
  background: var(--white);
  border-bottom: 1px solid var(--border);
  display: flex;
  align-items: center;
  padding: 0 28px;
  flex-shrink: 0;
}

.topbar-breadcrumb {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 14px;
  font-weight: 600;
  color: var(--text);
}

.bread-sep { font-size: 16px; }

.main-content {
  flex: 1;
  padding: 24px 28px;
  overflow-y: auto;
}

/* ============ Element Plus Overrides ============ */
.el-table {
  --el-table-border-color: var(--border);
  --el-table-header-bg-color: #f7fafc;
  font-size: 13px;
}

.el-table th.el-table__cell {
  color: var(--text2);
  font-weight: 600;
  font-size: 12px;
}

.el-switch.is-checked .el-switch__core {
  background-color: var(--primary);
  border-color: var(--primary);
}

.el-pagination {
  margin-top: 16px;
  justify-content: flex-end;
}

.el-button--primary {
  --el-button-bg-color: var(--primary);
  --el-button-border-color: var(--primary);
}

.el-button--danger {
  --el-button-bg-color: var(--danger);
  --el-button-border-color: var(--danger);
}
</style>
