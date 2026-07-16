<script setup lang="ts">
import { ref, onMounted } from 'vue'
import axios from 'axios'

const loading = ref(true)
const healthStatus = ref('检测中...')
const healthTagType = ref<'info' | 'success' | 'danger'>('info')

const demoList = ref<any[]>([])
const demoLoading = ref(false)
const demoError = ref('')

const fetchHealth = async () => {
  try {
    const res = await axios.get('/api/actuator/health')
    if (res.data.status === 'UP') {
      healthStatus.value = '服务运行中'
      healthTagType.value = 'success'
    } else {
      healthStatus.value = '服务异常'
      healthTagType.value = 'danger'
    }
  } catch {
    healthStatus.value = '无法连接'
    healthTagType.value = 'danger'
  }
}

const fetchDemoList = async () => {
  demoLoading.value = true
  demoError.value = ''
  try {
    const res = await axios.get('/api/demo/list')
    if (res.data.code === 200) {
      demoList.value = res.data.data
    } else {
      demoError.value = res.data.message || '接口返回异常'
    }
  } catch (e: any) {
    demoError.value = e.message || '请求失败'
  } finally {
    demoLoading.value = false
  }
}

onMounted(async () => {
  await fetchHealth()
  loading.value = false
  await fetchDemoList()
})
</script>

<template>
  <div class="admin-app">
    <!-- Header -->
    <header class="topbar">
      <div class="topbar-inner">
        <div class="brand">
          <span class="brand-icon">☁</span>
          <h1>邻鲜优选</h1>
          <span class="brand-sub">管理后台</span>
        </div>
        <div class="topbar-right">
          <span class="status-dot" :class="{ up: healthTagType === 'success' }" />
          <span class="status-text">{{ healthStatus }}</span>
        </div>
      </div>
    </header>

    <!-- Main -->
    <main class="main">
      <div class="content">
        <!-- 连通性卡片 -->
        <section class="card">
          <div class="card-header">
            <div class="card-title-group">
              <span class="card-icon">◎</span>
              <h2>全链路连通性验证</h2>
            </div>
            <button class="btn-refresh" :disabled="demoLoading" @click="fetchDemoList">
              <span v-if="demoLoading" class="spin">⟳</span>
              <span v-else>刷新数据</span>
            </button>
          </div>

          <div class="card-body">
            <div v-if="demoError" class="alert alert-error">
              <span class="alert-icon">!</span>
              数据库连通验证失败：{{ demoError }}
            </div>
            <div v-if="!demoError && !demoLoading && demoList.length > 0" class="alert alert-ok">
              <span class="alert-icon">✓</span>
              全链路连通验证通过
            </div>

            <table v-if="demoList.length > 0" class="data-table">
              <thead>
                <tr>
                  <th class="col-id">ID</th>
                  <th class="col-name">名称</th>
                  <th class="col-desc">描述</th>
                  <th class="col-time">时间</th>
                </tr>
              </thead>
              <tbody>
                <tr v-for="item in demoList" :key="item.id">
                  <td class="col-id">{{ item.id }}</td>
                  <td>{{ item.name }}</td>
                  <td class="text-muted">{{ item.description }}</td>
                  <td class="text-muted col-time">{{ item.createTime }}</td>
                </tr>
              </tbody>
            </table>

            <div v-if="!demoLoading && demoList.length === 0 && !demoError" class="empty">
              暂无数据，请确认数据库已初始化
            </div>
          </div>
        </section>

        <!-- 服务状态卡片 -->
        <section class="card">
          <div class="card-header">
            <div class="card-title-group">
              <span class="card-icon">◉</span>
              <h2>服务状态</h2>
            </div>
          </div>
          <div class="card-body">
            <div class="status-grid">
              <div class="status-item">
                <span class="status-label">后端地址</span>
                <span class="status-val">localhost:8080</span>
              </div>
              <div class="status-item">
                <span class="status-label">API 前缀</span>
                <span class="status-val">/api</span>
              </div>
              <div class="status-item">
                <span class="status-label">健康检查</span>
                <span class="status-val">/api/actuator/health</span>
              </div>
              <div class="status-item">
                <span class="status-label">Demo 接口</span>
                <span class="status-val">/api/demo/list</span>
              </div>
              <div class="status-item">
                <span class="status-label">数据库</span>
                <span class="status-val">MySQL 8.0</span>
                <span class="status-port">:3306</span>
              </div>
              <div class="status-item">
                <span class="status-label">缓存</span>
                <span class="status-val">Redis 7</span>
                <span class="status-port">:6379</span>
              </div>
            </div>
          </div>
        </section>
      </div>
    </main>

    <!-- Footer -->
    <footer class="app-footer">
      <span>邻鲜优选 © 2026 — V1.0</span>
    </footer>
  </div>
</template>

<style>
/* ============ CSS Variables & Reset ============ */
:root {
  --sky-50:  #E6F2FF;
  --sky-100: #C7E4FF;
  --sky-200: #96CFFF;
  --sky-300: #66B8FF;
  --sky-400: #40A4FF;
  --sky-500: #1A8BFF;
  --sky-600: #0070DB;
  --sky-700: #005BA6;
  --white:   #FFFFFF;
  --text:    #152537;
  --text2:   #5C80A0;
  --text3:   #8DAECC;
  --accent:  #FF8C42;
  --ok:      #1A8BFF;
  --err:     #E8737A;
  --err-bg:  #FEF0F0;
  --radius:  12px;
  --shadow:  0 2px 16px rgba(26, 139, 255, 0.10);
}

* { margin: 0; padding: 0; box-sizing: border-box; }

body {
  font-family: "Inter", -apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", sans-serif;
  background: var(--sky-50);
  color: var(--text);
  -webkit-font-smoothing: antialiased;
}

/* ============ Layout ============ */
.admin-app {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
}

/* ============ Top Bar ============ */
.topbar {
  background: var(--white);
  border-bottom: 1px solid var(--sky-100);
  position: sticky;
  top: 0;
  z-index: 100;
  backdrop-filter: blur(12px);
  background: rgba(255, 255, 255, 0.92);
}

.topbar-inner {
  max-width: 1160px;
  margin: 0 auto;
  padding: 0 28px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.brand {
  display: flex;
  align-items: center;
  gap: 10px;
}

.brand-icon {
  font-size: 22px;
  color: var(--sky-500);
}

.brand h1 {
  font-size: 18px;
  font-weight: 700;
  color: var(--text);
  letter-spacing: -0.3px;
}

.brand-sub {
  font-size: 12px;
  color: var(--sky-500);
  background: var(--sky-100);
  padding: 3px 10px;
  border-radius: 20px;
  font-weight: 500;
}

.topbar-right {
  display: flex;
  align-items: center;
  gap: 8px;
  font-size: 13px;
  color: var(--text2);
}

.status-dot {
  width: 7px;
  height: 7px;
  border-radius: 50%;
  background: var(--text3);
  transition: background 0.3s;
}

.status-dot.up {
  background: var(--sky-400);
  box-shadow: 0 0 6px rgba(64, 164, 255, 0.5);
}

/* ============ Main ============ */
.main {
  flex: 1;
  padding: 32px 0 48px;
}

.content {
  max-width: 1160px;
  margin: 0 auto;
  padding: 0 28px;
  display: flex;
  flex-direction: column;
  gap: 20px;
}

/* ============ Card ============ */
.card {
  background: var(--white);
  border-radius: var(--radius);
  box-shadow: var(--shadow);
  border: 1px solid var(--sky-100);
  overflow: hidden;
  transition: box-shadow 0.25s;
}

.card:hover {
  box-shadow: 0 4px 24px rgba(26, 139, 255, 0.14);
}

.card-header {
  padding: 20px 24px;
  border-bottom: 1px solid var(--sky-50);
  display: flex;
  align-items: center;
  justify-content: space-between;
}

.card-title-group {
  display: flex;
  align-items: center;
  gap: 10px;
}

.card-icon {
  font-size: 18px;
  color: var(--sky-400);
}

.card-header h2 {
  font-size: 15px;
  font-weight: 600;
  color: var(--text);
}

.card-body {
  padding: 20px 24px;
}

/* ============ Button ============ */
.btn-refresh {
  padding: 7px 18px;
  font-size: 13px;
  font-weight: 500;
  border: 1px solid var(--sky-200);
  background: var(--white);
  color: var(--sky-600);
  border-radius: 8px;
  cursor: pointer;
  transition: all 0.2s;
  display: flex;
  align-items: center;
  gap: 4px;
}

.btn-refresh:hover {
  background: var(--sky-50);
  border-color: var(--sky-300);
}

.btn-refresh:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

.spin {
  display: inline-block;
  animation: spin 1s linear infinite;
}

@keyframes spin {
  from { transform: rotate(0deg); }
  to   { transform: rotate(360deg); }
}

/* ============ Alerts ============ */
.alert {
  padding: 14px 18px;
  border-radius: 10px;
  font-size: 13px;
  font-weight: 500;
  margin-bottom: 18px;
  display: flex;
  align-items: center;
  gap: 10px;
}

.alert-icon {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 13px;
  font-weight: 700;
  flex-shrink: 0;
}

.alert-ok {
  background: var(--sky-50);
  color: var(--sky-600);
  border: 1px solid var(--sky-100);
}

.alert-ok .alert-icon {
  background: var(--sky-400);
  color: var(--white);
}

.alert-error {
  background: var(--err-bg);
  color: #C0392B;
  border: 1px solid #FADBD8;
}

.alert-error .alert-icon {
  background: var(--err);
  color: var(--white);
}

/* ============ Table ============ */
.data-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 14px;
}

.data-table thead {
  background: var(--sky-50);
}

.data-table th {
  text-align: left;
  padding: 12px 16px;
  font-weight: 600;
  font-size: 12px;
  text-transform: uppercase;
  letter-spacing: 0.6px;
  color: var(--text2);
  border-bottom: 2px solid var(--sky-100);
}

.data-table td {
  padding: 14px 16px;
  border-bottom: 1px solid var(--sky-50);
}

.data-table tbody tr {
  transition: background 0.15s;
}

.data-table tbody tr:hover {
  background: var(--sky-50);
}

.data-table tbody tr:last-child td {
  border-bottom: none;
}

.col-id { width: 64px; color: var(--text2); }
.col-time { width: 180px; text-align: right; }
.text-muted { color: var(--text2); }

/* ============ Status Grid ============ */
.status-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(280px, 1fr));
  gap: 2px;
  background: var(--sky-50);
  border-radius: 10px;
  overflow: hidden;
  border: 1px solid var(--sky-50);
}

.status-item {
  background: var(--white);
  padding: 16px 18px;
  display: flex;
  align-items: center;
  justify-content: space-between;
  transition: background 0.15s;
}

.status-item:hover {
  background: #FAFDFF;
}

.status-label {
  font-size: 13px;
  color: var(--text2);
}

.status-val {
  font-size: 14px;
  font-weight: 600;
  color: var(--text);
  font-family: "SF Mono", "Cascadia Code", "Consolas", monospace;
}

.status-port {
  font-size: 12px;
  color: var(--text3);
  margin-left: 2px;
}

/* ============ Empty ============ */
.empty {
  text-align: center;
  padding: 32px 16px;
  color: var(--text3);
  font-size: 14px;
}

/* ============ Footer ============ */
.app-footer {
  text-align: center;
  padding: 20px;
  font-size: 12px;
  color: var(--text3);
  border-top: 1px solid var(--sky-100);
  background: var(--white);
}

/* ============ Element Plus Overrides ============ */
/* 由于我们不使用 Element Plus 组件了，移除其默认样式对 body 的影响 */
</style>
