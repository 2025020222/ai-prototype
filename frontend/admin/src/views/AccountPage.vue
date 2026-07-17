<script setup lang="ts">
import { reactive, ref } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { changePassword } from '@/api/adminUser'
import { clearLogin } from '@/stores/adminAuth'

const router = useRouter()

// ============ 表单状态 ============
const form = reactive({
  oldPassword: '',
  newPassword: '',
  confirmPassword: '',
})

const oldPasswordError = ref('')
const newPasswordError = ref('')
const confirmPasswordError = ref('')
const submitting = ref(false)

// ============ 前端校验 ============
function validate(): boolean {
  oldPasswordError.value = ''
  newPasswordError.value = ''
  confirmPasswordError.value = ''

  if (!form.oldPassword) {
    oldPasswordError.value = '请输入原密码'
    return false
  }
  if (!form.newPassword) {
    newPasswordError.value = '请输入新密码'
    return false
  }
  if (form.newPassword.length < 6 || form.newPassword.length > 20) {
    newPasswordError.value = '密码长度 6-20 位，需包含字母和数字'
    return false
  }
  if (!/^(?=.*[a-zA-Z])(?=.*\d).+$/.test(form.newPassword)) {
    newPasswordError.value = '密码长度 6-20 位，需包含字母和数字'
    return false
  }
  if (form.newPassword !== form.confirmPassword) {
    confirmPasswordError.value = '两次输入的新密码不一致'
    return false
  }
  return true
}

// ============ 提交 ============
async function handleSubmit() {
  if (!validate()) return

  submitting.value = true

  try {
    await changePassword({
      oldPassword: form.oldPassword,
      newPassword: form.newPassword,
      confirmPassword: form.confirmPassword,
    })

    // 修改成功：提示 → 清除登录态 → 跳转登录页
    ElMessage.success('密码修改成功，请重新登录')
    clearLogin()
    setTimeout(() => {
      router.replace('/login')
    }, 1000)
  } catch (err: any) {
    const msg = err.message || '网络异常，请稍后重试'

    // 根据错误信息定位到具体字段
    if (msg.includes('原密码')) {
      oldPasswordError.value = msg
    } else if (msg.includes('新密码') && msg.includes('旧密码')) {
      newPasswordError.value = msg
    } else if (msg.includes('不一致')) {
      confirmPasswordError.value = msg
    } else if (msg.includes('密码长度') || msg.includes('字母和数字')) {
      newPasswordError.value = msg
    } else {
      ElMessage.error(msg)
    }
  } finally {
    submitting.value = false
  }
}

// ============ 清空各字段错误 ============
function clearOldPasswordError() { oldPasswordError.value = '' }
function clearNewPasswordError() { newPasswordError.value = '' }
function clearConfirmPasswordError() { confirmPasswordError.value = '' }
</script>

<template>
  <div class="account-page">
    <div class="page-card">
      <h2 class="page-title">修改密码</h2>

      <form class="account-form" @submit.prevent="handleSubmit">
        <!-- 原密码 -->
        <div class="form-item" :class="{ 'has-error': oldPasswordError }">
          <label class="form-label">原密码</label>
          <input
            v-model="form.oldPassword"
            type="password"
            placeholder="请输入原密码"
            :disabled="submitting"
            autocomplete="current-password"
            @input="clearOldPasswordError"
          />
          <span v-if="oldPasswordError" class="item-error">{{ oldPasswordError }}</span>
        </div>

        <!-- 新密码 -->
        <div class="form-item" :class="{ 'has-error': newPasswordError }">
          <label class="form-label">新密码</label>
          <input
            v-model="form.newPassword"
            type="password"
            placeholder="6-20位，需包含字母和数字"
            :disabled="submitting"
            autocomplete="new-password"
            @input="clearNewPasswordError"
          />
          <span v-if="newPasswordError" class="item-error">{{ newPasswordError }}</span>
        </div>

        <!-- 确认新密码 -->
        <div class="form-item" :class="{ 'has-error': confirmPasswordError }">
          <label class="form-label">确认新密码</label>
          <input
            v-model="form.confirmPassword"
            type="password"
            placeholder="请再次输入新密码"
            :disabled="submitting"
            autocomplete="new-password"
            @input="clearConfirmPasswordError"
          />
          <span v-if="confirmPasswordError" class="item-error">{{ confirmPasswordError }}</span>
        </div>

        <!-- 提交按钮 -->
        <button
          type="submit"
          class="btn-submit"
          :disabled="submitting"
        >
          <span v-if="submitting" class="btn-loading"></span>
          {{ submitting ? '提交中...' : '确认修改' }}
        </button>
      </form>
    </div>
  </div>
</template>

<style scoped>
.account-page {
  display: flex;
  justify-content: center;
  padding-top: 20px;
}

.page-card {
  background: #ffffff;
  border-radius: 12px;
  box-shadow: 0 1px 4px rgba(0, 0, 0, 0.04);
  width: 480px;
  padding: 36px 40px;
}

.page-title {
  font-size: 18px;
  font-weight: 700;
  color: #1d2b3a;
  margin: 0 0 28px;
}

/* ============ 表单 ============ */
.account-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.form-item {
  display: flex;
  flex-direction: column;
  gap: 6px;
}

.form-label {
  font-size: 13px;
  font-weight: 600;
  color: #5c7b9a;
}

.form-item input {
  height: 42px;
  border: 1px solid #e4ecf3;
  border-radius: 8px;
  padding: 0 14px;
  font-size: 14px;
  color: #1d2b3a;
  outline: none;
  transition: border-color 0.2s;
  background: #fafbfc;
}

.form-item input:focus {
  border-color: #2e8b57;
  background: #fff;
}

.form-item input:disabled {
  background: #f5f7fa;
  color: #b0bec5;
  cursor: not-allowed;
}

.form-item.has-error input {
  border-color: #e84545;
}

.item-error {
  font-size: 12px;
  color: #e84545;
}

/* ============ 按钮 ============ */
.btn-submit {
  width: 100%;
  height: 42px;
  background: #2e8b57;
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  transition: background 0.2s;
  margin-top: 4px;
}

.btn-submit:hover:not(:disabled) {
  background: #267349;
}

.btn-submit:disabled {
  background: #a0c8b0;
  cursor: not-allowed;
}

.btn-loading {
  width: 14px;
  height: 14px;
  border: 2px solid rgba(255, 255, 255, 0.3);
  border-top-color: #fff;
  border-radius: 50%;
  animation: spin 0.6s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}
</style>
