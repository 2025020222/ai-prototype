<script setup lang="ts">
import { ref, reactive, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { adminLogin } from '@/api/adminUser'
import { saveLogin } from '@/stores/adminAuth'

const router = useRouter()

// ============ 表单状态 ============
const form = reactive({
  account: '',
  password: '',
})

const accountError = ref('')
const passwordError = ref('')
const errorMsg = ref('')
const submitting = ref(false)
const lockedUntil = ref<string | null>(null)
let countdownTimer: ReturnType<typeof setInterval> | null = null

// ============ 计算锁定剩余时间 ============
function startCountdown(until: string) {
  lockedUntil.value = until
  stopCountdown()
  countdownTimer = setInterval(() => {
    const now = new Date().getTime()
    const end = new Date(until).getTime()
    const diff = end - now
    if (diff <= 0) {
      lockedUntil.value = null
      errorMsg.value = ''
      stopCountdown()
      return
    }
    const minutes = Math.floor(diff / 60000)
    const seconds = Math.floor((diff % 60000) / 1000)
    errorMsg.value = `账号已被锁定，请 ${minutes} 分 ${seconds} 秒后再试`
  }, 1000)
}

function stopCountdown() {
  if (countdownTimer) {
    clearInterval(countdownTimer)
    countdownTimer = null
  }
}

onUnmounted(() => {
  stopCountdown()
})

// ============ 表单校验 ============
function validate(): boolean {
  accountError.value = ''
  passwordError.value = ''
  errorMsg.value = ''

  if (!form.account.trim()) {
    accountError.value = '请输入账号'
    return false
  }
  if (!form.password) {
    passwordError.value = '请输入密码'
    return false
  }
  return true
}

// ============ 登录 ============
async function handleLogin() {
  if (!validate()) return

  submitting.value = true
  errorMsg.value = ''

  try {
    const res = await adminLogin({
      account: form.account.trim(),
      password: form.password,
    })

    // 登录成功
    saveLogin({
      token: res.data.token,
      adminInfo: res.data.adminInfo,
      expireAt: res.data.expireAt,
    })

    // 跳转到商品管理首页
    router.replace('/products')
  } catch (err: any) {
    const msg: string = err.message || '网络异常，请稍后重试'

    // 检查是否返回了锁定数据（从 error.response 中提取）
    if (err.response?.data?.data?.lockedUntil) {
      const until = err.response.data.data.lockedUntil
      errorMsg.value = msg
      startCountdown(until)
    } else {
      errorMsg.value = msg
    }

    // 清空密码
    form.password = ''
  } finally {
    submitting.value = false
  }
}

// ============ 回车登录 ============
function onKeydown(e: KeyboardEvent) {
  if (e.key === 'Enter' && !submitting.value) {
    handleLogin()
  }
}
</script>

<template>
  <div class="login-page" @keydown="onKeydown">
    <div class="login-card">
      <!-- 顶部品牌 -->
      <div class="card-header">
        <span class="brand-icon">🍃</span>
        <h1 class="brand-title">欢迎登录</h1>
        <p class="brand-subtitle">后台管理中心</p>
      </div>

      <!-- 表单 -->
      <form class="login-form" @submit.prevent="handleLogin">
        <!-- 全局错误提示 -->
        <div v-if="errorMsg" class="form-error">{{ errorMsg }}</div>

        <!-- 账号 -->
        <div class="input-group" :class="{ 'has-error': accountError }">
          <span class="input-icon">👤</span>
          <input
            v-model="form.account"
            type="text"
            placeholder="账号"
            :disabled="submitting || !!lockedUntil"
            autocomplete="username"
            @input="accountError = ''"
          />
          <span v-if="accountError" class="field-error">{{ accountError }}</span>
        </div>

        <!-- 密码 -->
        <div class="input-group" :class="{ 'has-error': passwordError }">
          <span class="input-icon">🔒</span>
          <input
            v-model="form.password"
            type="password"
            placeholder="密码"
            :disabled="submitting || !!lockedUntil"
            autocomplete="current-password"
            @input="passwordError = ''"
          />
          <span v-if="passwordError" class="field-error">{{ passwordError }}</span>
        </div>

        <!-- 登录按钮 -->
        <button
          type="submit"
          class="btn-login"
          :disabled="submitting || !!lockedUntil"
        >
          <span v-if="submitting" class="btn-loading"></span>
          {{ submitting ? '登录中...' : '登 录' }}
        </button>
      </form>

      <!-- 底部版本号 -->
      <p class="card-footer">邻鲜优选后台管理系统 V4.0</p>
    </div>
  </div>
</template>

<style scoped>
/* ============ 页面背景 ============ */
.login-page {
  min-height: 100vh;
  display: flex;
  align-items: center;
  justify-content: center;
  background: #f0f5f8;
  padding: 20px;
}

/* ============ 登录卡片 ============ */
.login-card {
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 4px 24px rgba(0, 0, 0, 0.08);
  width: 420px;
  padding: 48px 40px 36px;
}

.card-header {
  text-align: center;
  margin-bottom: 32px;
}

.brand-icon {
  font-size: 42px;
  display: block;
  margin-bottom: 12px;
}

.brand-title {
  font-size: 20px;
  font-weight: 700;
  color: #1d2b3a;
  margin: 0 0 4px;
}

.brand-subtitle {
  font-size: 13px;
  color: #9ab2c7;
  margin: 0;
}

/* ============ 表单 ============ */
.login-form {
  display: flex;
  flex-direction: column;
  gap: 16px;
}

.form-error {
  background: #fff0f0;
  color: #e84545;
  font-size: 13px;
  padding: 10px 14px;
  border-radius: 6px;
  border: 1px solid #ffd4d4;
  line-height: 1.5;
}

.input-group {
  position: relative;
}

.input-group input {
  width: 100%;
  height: 44px;
  border: 1px solid #e4ecf3;
  border-radius: 8px;
  padding: 0 14px 0 40px;
  font-size: 14px;
  color: #1d2b3a;
  outline: none;
  transition: border-color 0.2s;
  background: #fafbfc;
}

.input-group input:focus {
  border-color: #2e8b57;
  background: #fff;
}

.input-group input:disabled {
  background: #f5f7fa;
  color: #b0bec5;
  cursor: not-allowed;
}

.input-group.has-error input {
  border-color: #e84545;
}

.input-icon {
  position: absolute;
  left: 14px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 16px;
  line-height: 1;
  pointer-events: none;
}

.field-error {
  position: absolute;
  left: 0;
  bottom: -18px;
  font-size: 12px;
  color: #e84545;
}

/* ============ 按钮 ============ */
.btn-login {
  width: 100%;
  height: 44px;
  background: #2e8b57;
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: background 0.2s;
  margin-top: 8px;
}

.btn-login:hover:not(:disabled) {
  background: #267349;
}

.btn-login:disabled {
  background: #a0c8b0;
  cursor: not-allowed;
}

.btn-loading {
  width: 16px;
  height: 16px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.6s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}

/* ============ 底部 ============ */
.card-footer {
  text-align: center;
  font-size: 12px;
  color: #9ab2c7;
  margin: 28px 0 0;
}
</style>
