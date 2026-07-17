<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { userApi } from '../api/user'
import { saveAuth, authState } from '../stores/auth'

const router = useRouter()

const isRegisterMode = ref(false)
const account = ref('')
const password = ref('')
const confirmPassword = ref('')
const showPassword = ref(false)
const submitting = ref(false)

const formTitle = () => isRegisterMode.value ? '注册' : '登录'
const btnText = () => isRegisterMode.value ? '注册' : '登录'
const switchText = () => isRegisterMode.value
  ? '已经创建账号？登录账号'
  : '没有创建账号？创建账户'

function toggleMode() {
  isRegisterMode.value = !isRegisterMode.value
  password.value = ''
  confirmPassword.value = ''
  showPassword.value = false
}

function togglePassword() {
  showPassword.value = !showPassword.value
}

function validate(): string | null {
  const acc = account.value.trim()
  if (!acc) return '请输入账号/手机号'
  if (!/^1[3-9]\d{9}$/.test(acc)) return '账号须为11位手机号'
  if (!password.value) return '请输入密码'
  if (password.value.length < 6) return '密码长度至少6位'
  if (isRegisterMode.value) {
    if (!confirmPassword.value) return '请确认密码'
    if (password.value !== confirmPassword.value) return '两次密码输入不一致'
  }
  return null
}

async function doAuth() {
  const err = validate()
  if (err) {
    showToast(err)
    return
  }
  submitting.value = true
  try {
    let res
    if (isRegisterMode.value) {
      res = await userApi.register({
        account: account.value.trim(),
        password: password.value,
        confirmPassword: confirmPassword.value,
      })
    } else {
      res = await userApi.login({
        account: account.value.trim(),
        password: password.value,
      })
    }
    saveAuth(res.data)
    showToast(isRegisterMode.value ? '注册成功' : '登录成功')
    setTimeout(() => router.replace('/'), 300)
  } catch {
    // 错误已在拦截器中 toast
  } finally {
    submitting.value = false
  }
}

onMounted(() => {
  if (authState.isLoggedIn) {
    router.replace('/')
  }
})
</script>

<template>
  <div class="auth-page">
    <van-nav-bar
      title="登录"
      left-arrow
      @click-left="router.back()"
    />

    <!-- Banner -->
    <div class="auth-banner">
      <div class="brand">🍃<br>邻鲜优选</div>
    </div>

    <!-- Form -->
    <div class="auth-form">
      <h2 class="form-title">{{ formTitle() }}</h2>

      <div class="input-group">
        <span class="input-icon">👤</span>
        <input
          v-model="account"
          type="text"
          placeholder="请输入账号/手机号"
          maxlength="11"
          autocomplete="off"
          :disabled="submitting"
        />
      </div>

      <div class="input-group">
        <span class="input-icon">🔒</span>
        <input
          v-model="password"
          :type="showPassword ? 'text' : 'password'"
          placeholder="请输入密码"
          autocomplete="off"
          :disabled="submitting"
        />
        <span class="eye-icon" @click="togglePassword()">
          {{ showPassword ? '🙈' : '👁' }}
        </span>
      </div>

      <div v-if="isRegisterMode" class="input-group">
        <span class="input-icon">🔒</span>
        <input
          v-model="confirmPassword"
          type="password"
          placeholder="请确认密码"
          autocomplete="off"
          :disabled="submitting"
        />
      </div>

      <button
        class="auth-btn"
        :disabled="submitting"
        @click="doAuth()"
      >
        {{ submitting ? '提交中...' : btnText() }}
      </button>

      <div class="auth-switch">
        <a @click="toggleMode()">{{ switchText() }}</a>
      </div>
    </div>
  </div>
</template>

<style scoped>
.auth-page {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 0 0 40px;
  background: linear-gradient(180deg, #D6E8FB 0%, #F5F8FD 60%);
}

/* Banner */
.auth-banner {
  width: calc(100% - 48px);
  height: 150px;
  border-radius: 20px;
  overflow: hidden;
  margin-top: 12px;
  margin-bottom: 20px;
  display: flex;
  align-items: center;
  justify-content: center;
  background: linear-gradient(135deg, #5BA0F5, #4A90D9);
  box-shadow: 0 4px 20px rgba(74, 144, 217, 0.2);
}
.brand {
  font-size: 32px;
  text-align: center;
  color: #fff;
  font-weight: 700;
  letter-spacing: 2px;
  line-height: 1.4;
}

/* Form Card */
.auth-form {
  width: calc(100% - 48px);
  max-width: 340px;
  background: #fff;
  border-radius: 16px;
  padding: 28px 22px;
  box-shadow: 0 6px 24px rgba(74, 144, 217, 0.10);
}
.form-title {
  font-size: 20px;
  font-weight: 700;
  text-align: center;
  margin-bottom: 22px;
  color: #1A2233;
}

/* Input */
.input-group {
  position: relative;
  margin-bottom: 16px;
}
.input-icon {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  font-size: 16px;
  color: #8F9CAA;
  z-index: 1;
}
.input-group input {
  width: 100%;
  padding: 12px 16px 12px 38px;
  border: 1px solid #DCE7F5;
  border-radius: 10px;
  font-size: 14px;
  outline: none;
  transition: border-color 0.25s, box-shadow 0.25s;
  background: #FAFCFF;
  color: #1A2233;
}
.input-group input:focus {
  border-color: #4A90D9;
  box-shadow: 0 0 0 3px rgba(74, 144, 217, 0.10);
  background: #fff;
}
.input-group input:disabled {
  opacity: 0.6;
}
.eye-icon {
  position: absolute;
  right: 12px;
  top: 50%;
  transform: translateY(-50%);
  cursor: pointer;
  font-size: 16px;
  user-select: none;
}

/* Button */
.auth-btn {
  width: 100%;
  padding: 13px;
  background: linear-gradient(135deg, #5BA0F5, #4A90D9);
  color: #fff;
  border: none;
  border-radius: 24px;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  margin-top: 6px;
  transition: opacity 0.2s;
}
.auth-btn:hover {
  opacity: 0.9;
}
.auth-btn:disabled {
  opacity: 0.55;
  cursor: not-allowed;
}

/* Switch link */
.auth-switch {
  text-align: center;
  margin-top: 18px;
  font-size: 13px;
  color: #8F9CAA;
}
.auth-switch a {
  color: #4A90D9;
  cursor: pointer;
  font-weight: 600;
  text-decoration: none;
}
.auth-switch a:hover {
  text-decoration: underline;
}
</style>
