<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { authState, restoreAuth } from '../stores/auth'
import { userApi } from '../api/user'

const router = useRouter()
const checking = ref(true)
const healthOk = ref(false)

async function init() {
  // 尝试从 localStorage 恢复
  const restored = restoreAuth()

  // 如果恢复了 token，验证其有效性
  if (restored) {
    try {
      const res = await userApi.check()
      if (res.data.valid) {
        // 从后端拉取最新用户信息
        const profile = await userApi.getProfile()
        Object.assign(authState, {
          userId: profile.data.userId,
          account: profile.data.account,
          nickname: profile.data.nickname,
          avatar: profile.data.avatar,
          gender: profile.data.gender,
          realName: profile.data.realName,
          phoneBound: profile.data.phoneBound,
          phoneMask: profile.data.phoneMask,
          balance: profile.data.balance,
        })
      }
    } catch {
      // token 无效，清除
      const { clearAuth } = await import('../stores/auth')
      clearAuth()
    }
  }

  // 验证后端连通性
  try {
    const res = await fetch('/api/actuator/health')
    const data = await res.json()
    healthOk.value = data.status === 'UP'
  } catch { /* ignore */ }

  checking.value = false
}

function goLogin() {
  router.push('/login')
}

function goProfile() {
  router.push('/profile')
}

onMounted(init)
</script>

<template>
  <div class="home-page">
    <van-nav-bar fixed placeholder>
      <template #title>
        <span class="nav-title">邻鲜优选</span>
      </template>
      <template #right>
        <span class="conn-badge" :class="{ on: healthOk }">
          <span class="conn-dot" />
          {{ healthOk ? '在线' : '离线' }}
        </span>
      </template>
    </van-nav-bar>

    <!-- Hero Banner -->
    <section class="hero">
      <div class="hero-bg"></div>
      <div class="hero-content">
        <p class="hero-eyebrow">社区生鲜 · 品质直达</p>
        <h2>新鲜每一天</h2>
      </div>
    </section>

    <!-- 用户状态 -->
    <section class="section" v-if="!checking">
      <div class="user-card">
        <template v-if="authState.isLoggedIn">
          <div class="user-avatar">{{ (authState.nickname || '邻')[0] }}</div>
          <div class="user-info">
            <div class="user-name">你好，{{ authState.nickname }}</div>
            <div class="user-balance">余额：¥{{ authState.balance.toFixed(2) }}</div>
          </div>
          <button class="btn-outline" @click="goProfile()">资料</button>
        </template>
        <template v-else>
          <div class="user-avatar">👤</div>
          <div class="user-info">
            <div class="user-name">邻鲜用户</div>
            <div class="user-hint">登录后可下单购买</div>
          </div>
          <button class="btn-primary" @click="goLogin()">登录</button>
        </template>
      </div>
    </section>

    <!-- 加载状态 -->
    <section class="section" v-if="checking">
      <div class="loading-wrap">
        <van-loading size="24" vertical>加载中...</van-loading>
      </div>
    </section>

    <footer class="footer">
      <p>邻鲜优选 © 2026 — V1.0</p>
    </footer>
  </div>
</template>

<style scoped>
.home-page {
  min-height: 100vh;
}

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
  color: #8DAECC;
  background: #E6F2FF;
  padding: 4px 10px;
  border-radius: 20px;
  transition: all 0.3s;
}
.conn-badge.on {
  color: #0070DB;
  background: #C7E4FF;
}
.conn-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: #8DAECC;
  display: inline-block;
  transition: background 0.3s;
}
.conn-badge.on .conn-dot {
  background: #40A4FF;
}

/* Hero */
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
  color: #fff;
  letter-spacing: -0.5px;
  line-height: 1.2;
}

/* Section */
.section {
  padding: 20px 16px 0;
}

.user-card {
  background: #fff;
  border-radius: 14px;
  padding: 18px 20px;
  display: flex;
  align-items: center;
  gap: 14px;
  box-shadow: 0 2px 12px rgba(74, 144, 217, 0.08);
}
.user-avatar {
  width: 50px;
  height: 50px;
  min-width: 50px;
  border-radius: 50%;
  background: linear-gradient(135deg, #5BA0F5, #4A90D9);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  font-weight: 700;
}
.user-info {
  flex: 1;
}
.user-name {
  font-size: 16px;
  font-weight: 600;
  color: #1A2233;
}
.user-balance {
  font-size: 13px;
  color: #4A90D9;
  margin-top: 3px;
  font-weight: 500;
}
.user-hint {
  font-size: 13px;
  color: #8F9CAA;
  margin-top: 3px;
}

.btn-primary {
  padding: 8px 20px;
  background: linear-gradient(135deg, #5BA0F5, #4A90D9);
  color: #fff;
  border: none;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  white-space: nowrap;
}
.btn-outline {
  padding: 8px 20px;
  background: #fff;
  color: #4A90D9;
  border: 1px solid #4A90D9;
  border-radius: 20px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  white-space: nowrap;
}

.loading-wrap {
  display: flex;
  justify-content: center;
  padding: 40px 0;
}

.footer {
  text-align: center;
  padding: 32px 16px 16px;
}
.footer p {
  font-size: 12px;
  color: #8DAECC;
}
</style>
