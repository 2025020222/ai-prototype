<script setup lang="ts">
import { ref, onMounted } from 'vue'
import axios from 'axios'

const loading = ref(true)
const healthOk = ref(false)
const demoList = ref<any[]>([])
const demoLoading = ref(false)
const demoError = ref('')

const fetchHealth = async () => {
  try {
    const res = await axios.get('/api/actuator/health')
    healthOk.value = res.data.status === 'UP'
  } catch {
    healthOk.value = false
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
  <div class="web-app">
    <!-- 顶部导航 -->
    <van-nav-bar fixed placeholder>
      <template #title>
        <span class="nav-title">☁ 邻鲜优选</span>
      </template>
      <template #right>
        <span class="conn-badge" :class="{ on: healthOk }">
          <span class="conn-dot" />
          {{ healthOk ? '在线' : '离线' }}
        </span>
      </template>
    </van-nav-bar>

    <!-- Banner -->
    <section class="hero">
      <div class="hero-bg"></div>
      <div class="hero-content">
        <p class="hero-eyebrow">社区生鲜 · 品质直达</p>
        <h2>新鲜每一天</h2>
      </div>
    </section>

    <!-- 连通性验证 -->
    <section class="section">
      <div class="section-title">全链路连通性验证</div>
      <div class="cell-group">
        <div class="cell">
          <div class="cell-left">
            <span class="verify-badge" :class="{ ok: !demoError && demoList.length > 0, fail: demoError }">
              {{ demoError ? '验证失败' : demoList.length > 0 ? '验证通过' : '加载中...' }}
            </span>
          </div>
          <div class="cell-right">
            <button class="btn" :disabled="demoLoading" @click="fetchDemoList">
              <span v-if="demoLoading">加载中</span>
              <span v-else>刷新</span>
            </button>
          </div>
        </div>
      </div>

      <!-- 数据列表 -->
      <div v-if="demoList.length > 0" class="cell-group" style="margin-top: 10px;">
        <div class="section-subtitle">数据库连通数据</div>
        <div class="cell" v-for="item in demoList" :key="item.id">
          <div class="cell-left">
            <span class="cell-label">{{ item.name }}</span>
            <span class="cell-desc">{{ item.description }}</span>
          </div>
          <div class="cell-right">
            <span class="cell-time">{{ item.createTime }}</span>
          </div>
        </div>
      </div>

      <!-- 错误提示 -->
      <div v-if="demoError" class="cell-group" style="margin-top: 10px;">
        <div class="cell">
          <span class="error-text">错误：{{ demoError }}</span>
        </div>
      </div>

      <!-- 空状态 -->
      <div v-if="!demoLoading && demoList.length === 0 && !demoError" class="empty-state">
        <div class="empty-icon">☁</div>
        <p>暂无数据</p>
        <span>请确认数据库已初始化 t_demo 表</span>
      </div>
    </section>

    <!-- 服务状态 -->
    <section class="section">
      <div class="section-title">服务状态</div>
      <div class="cell-group">
        <div class="cell">
          <div class="cell-left">
            <span class="cell-label">后端服务</span>
          </div>
          <div class="cell-right">
            <span class="cell-val" :class="{ green: healthOk }">{{ healthOk ? '运行中' : '离线' }}</span>
          </div>
        </div>
        <div class="cell">
          <div class="cell-left">
            <span class="cell-label">API 地址</span>
          </div>
          <div class="cell-right">
            <span class="cell-val muted">localhost:8080/api</span>
          </div>
        </div>
        <div class="cell">
          <div class="cell-left">
            <span class="cell-label">数据库</span>
          </div>
          <div class="cell-right">
            <span class="cell-val">MySQL 8.0</span>
            <span class="cell-sub">:3306</span>
          </div>
        </div>
        <div class="cell">
          <div class="cell-left">
            <span class="cell-label">缓存</span>
          </div>
          <div class="cell-right">
            <span class="cell-val">Redis 7</span>
            <span class="cell-sub">:6379</span>
          </div>
        </div>
      </div>
    </section>

    <!-- Footer -->
    <footer class="footer">
      <p>邻鲜优选 © 2026 — V1.0</p>
    </footer>
  </div>
</template>

<style>
/* ============ CSS Variables ============ */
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
  --radius:  12px;
}

/* Vant CSS 变量覆盖 */
:root {
  --van-blue: var(--sky-400);
  --van-nav-bar-background: var(--white);
  --van-nav-bar-title-text-color: var(--text);
  --van-nav-bar-icon-color: var(--sky-500);
  --van-nav-bar-text-color: var(--sky-500);
  --van-cell-background: var(--white);
  --van-cell-text-color: var(--text);
  --van-cell-label-color: var(--text2);
  --van-button-primary-background: var(--sky-400);
  --van-button-primary-border-color: var(--sky-400);
  --van-button-border-radius: 8px;
  --van-tag-border-radius: 20px;
  --van-cell-group-inset-padding: 0 16px;
  --van-cell-group-inset-border-radius: var(--radius);
}

* { margin: 0; padding: 0; box-sizing: border-box; }

body {
  font-family: "Inter", -apple-system, BlinkMacSystemFont, "Segoe UI", "PingFang SC", "Hiragino Sans GB", "Microsoft YaHei", sans-serif;
  background: var(--sky-50);
  color: var(--text);
  -webkit-font-smoothing: antialiased;
}

/* ============ Layout ============ */
.web-app {
  min-height: 100vh;
  padding-bottom: 24px;
}

/* ============ Nav ============ */
.nav-title {
  font-size: 17px;
  font-weight: 700;
  letter-spacing: -0.3px;
}

.conn-badge {
  display: inline-flex;
  align-items: center;
  gap: 5px;
  font-size: 12px;
  color: var(--text3);
  background: var(--sky-50);
  padding: 4px 10px;
  border-radius: 20px;
  transition: all 0.3s;
}

.conn-badge.on {
  color: var(--sky-600);
  background: var(--sky-100);
}

.conn-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: var(--text3);
  display: inline-block;
  transition: background 0.3s;
}

.conn-badge.on .conn-dot {
  background: var(--sky-400);
}

/* ============ Hero ============ */
.hero {
  position: relative;
  background: linear-gradient(160deg, #40A4FF 0%, #1A8BFF 40%, #0070DB 100%);
  padding: 44px 24px 40px;
  overflow: hidden;
}

.hero-bg {
  position: absolute;
  inset: 0;
  background:
    radial-gradient(ellipse 80% 60% at 20% 80%, rgba(255,255,255,0.12) 0%, transparent 60%),
    radial-gradient(circle 200px at 85% 20%, rgba(255,255,255,0.08) 0%, transparent 50%);
}

.hero-content {
  position: relative;
  z-index: 1;
}

.hero-eyebrow {
  font-size: 12px;
  font-weight: 500;
  letter-spacing: 2px;
  text-transform: uppercase;
  color: rgba(255, 255, 255, 0.75);
  margin-bottom: 8px;
}

.hero h2 {
  font-size: 28px;
  font-weight: 700;
  color: var(--white);
  letter-spacing: -0.5px;
  line-height: 1.2;
}

/* ============ Section ============ */
.section {
  padding: 20px 16px 0;
}

.section-title {
  font-size: 13px;
  font-weight: 600;
  color: var(--text2);
  text-transform: uppercase;
  letter-spacing: 1.2px;
  padding: 0 4px 10px;
}

.section-subtitle {
  font-size: 12px;
  font-weight: 600;
  color: var(--text2);
  padding: 0 4px 8px;
  text-transform: uppercase;
  letter-spacing: 0.8px;
}

/* ============ Cell Group (替代 vant) ============ */
.cell-group {
  background: var(--white);
  border-radius: var(--radius);
  overflow: hidden;
  box-shadow: 0 2px 12px rgba(26, 139, 255, 0.10);
}

.cell {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px 18px;
  min-height: 52px;
}

.cell + .cell {
  border-top: 1px solid var(--sky-50);
}

.cell:active {
  background: #FAFDFF;
}

.cell-left {
  display: flex;
  flex-direction: column;
  gap: 3px;
  flex: 1;
  min-width: 0;
}

.cell-right {
  display: flex;
  align-items: center;
  gap: 6px;
  flex-shrink: 0;
}

.cell-label {
  font-size: 14px;
  color: var(--text);
  font-weight: 500;
}

.cell-desc {
  font-size: 12px;
  color: var(--text3);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.cell-val {
  font-size: 14px;
  color: var(--text);
  font-weight: 500;
}

.cell-val.green {
  color: var(--sky-500);
}

.cell-val.muted {
  color: var(--text2);
  font-family: "SF Mono", "Consolas", monospace;
  font-size: 13px;
}

.cell-sub {
  font-size: 12px;
  color: var(--text3);
}

.cell-time {
  font-size: 12px;
  color: var(--text3);
}

/* ============ Verify Badge ============ */
.verify-badge {
  font-size: 13px;
  font-weight: 600;
  color: var(--text3);
}

.verify-badge.ok {
  color: var(--sky-500);
}

.verify-badge.fail {
  color: #E8737A;
}

/* ============ Button ============ */
.btn {
  font-size: 13px;
  font-weight: 500;
  padding: 6px 16px;
  border-radius: 8px;
  border: 1px solid var(--sky-200);
  background: var(--white);
  color: var(--sky-500);
  cursor: pointer;
  transition: all 0.2s;
}

.btn:hover {
  background: var(--sky-50);
  border-color: var(--sky-300);
}

.btn:disabled {
  opacity: 0.5;
}

/* ============ Empty ============ */
.empty-state {
  text-align: center;
  padding: 40px 16px 32px;
}

.empty-icon {
  font-size: 40px;
  color: var(--sky-200);
  margin-bottom: 12px;
}

.empty-state p {
  font-size: 15px;
  font-weight: 600;
  color: var(--text2);
  margin-bottom: 4px;
}

.empty-state span {
  font-size: 12px;
  color: var(--text3);
}

/* ============ Error ============ */
.error-text {
  font-size: 13px;
  color: #E8737A;
  font-weight: 500;
}

/* ============ Footer ============ */
.footer {
  text-align: center;
  padding: 32px 16px 16px;
}

.footer p {
  font-size: 12px;
  color: var(--text3);
}
</style>
