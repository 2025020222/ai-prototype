<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast, showDialog } from 'vant'
import { userApi } from '../api/user'
import { orderApi } from '../api/order'
import { authState, updateAuthInfo, clearAuth } from '../stores/auth'

const router = useRouter()

const loading = ref(true)
const pendingCount = ref(0)

// 本地编辑值
const nickname = ref('')
const gender = ref(0)
const genderText = ref('未设置')
const showGenderSheet = ref(false)

const genderOptions = [
  { name: '男', value: 1 },
  { name: '女', value: 2 },
  { name: '未设置', value: 0 },
]

function onSelectGender(item: { name: string; value: number }) {
  gender.value = item.value
  genderText.value = item.name
  showGenderSheet.value = false
}

/** 获取昵称首字用于头像 */
function avatarChar(): string {
  if (authState.nickname && authState.nickname !== '邻鲜用户') {
    return authState.nickname[0]
  }
  return '邻'
}

async function loadProfile() {
  loading.value = true
  try {
    const res = await userApi.getProfile()
    updateAuthInfo(res.data)
    nickname.value = res.data.nickname
    gender.value = res.data.gender || 0
    genderText.value = genderOptions.find(g => g.value === gender.value)?.name || '未设置'
  } catch {
    nickname.value = authState.nickname
  } finally {
    loading.value = false
  }
}

async function editNickname() {
  const val = window.prompt('请输入新昵称', nickname.value)
  if (val !== null && val.trim()) {
    nickname.value = val.trim()
  }
}

function selectGender() {
  showGenderSheet.value = true
}

async function bindPhone() {
  if (authState.phoneBound) return
  const val = window.prompt('请输入11位手机号')
  if (!val || !/^1[3-9]\d{9}$/.test(val.trim())) {
    if (val) showToast('请输入正确的11位手机号')
    return
  }
  try {
    const res = await userApi.bind({ type: 'phone', value: val.trim() })
    updateAuthInfo(res.data)
    showToast('绑定成功')
  } catch { /* 已 toast */ }
}

async function bindRealName() {
  if (authState.realName) return
  const val = window.prompt('请输入真实姓名')
  if (!val || !val.trim()) return
  try {
    const res = await userApi.bind({ type: 'realName', value: val.trim() })
    updateAuthInfo(res.data)
    showToast('绑定成功')
  } catch { /* 已 toast */ }
}

async function updateProfile() {
  try {
    const res = await userApi.updateProfile({
      nickname: nickname.value,
      gender: gender.value,
    })
    updateAuthInfo(res.data)
    showToast('信息更新成功')
  } catch { /* 已 toast */ }
}

function handleLogout() {
  clearAuth()
  showToast('已退出登录')
  router.replace('/login')
}

async function fetchPendingCount() {
  try {
    const res = await orderApi.listOrders('pending', 1, 1)
    pendingCount.value = res.count || 0
  } catch { /* 静默失败 */ }
}

onMounted(() => {
  if (!authState.isLoggedIn) {
    router.replace('/login')
    return
  }
  loadProfile()
  fetchPendingCount()
})
</script>

<template>
  <div class="profile-page">
    <van-nav-bar
      title="我的"
    />

    <div v-if="loading" class="loading-wrap">
      <van-loading size="36" vertical>加载中...</van-loading>
    </div>

    <template v-else>
      <!-- ====== 用户信息卡片 ====== -->
      <div class="user-card">
        <div class="user-avatar">
          {{ avatarChar() }}
        </div>
        <div class="user-info">
          <div class="user-nick">{{ authState.nickname || '邻鲜用户' }}</div>
          <div class="user-balance">
            账户余额: <span class="bal-amount">¥{{ (authState.balance || 0).toFixed(2) }}</span>
          </div>
        </div>
      </div>

      <!-- ====== 快捷入口 ====== -->
      <div class="shortcut-grid">
        <div class="shortcut-item" @click="router.push('/orders?tab=pending')">
          <div class="sc-icon" style="background: #FFF8E8;">📋</div>
          <div class="sc-label">待付款</div>
          <span class="sc-badge" v-if="pendingCount > 0">
            {{ pendingCount > 99 ? '99+' : pendingCount }}
          </span>
        </div>
        <div class="shortcut-item" @click="router.push('/favorites')">
          <div class="sc-icon" style="background: #FFF5E8;">⭐</div>
          <div class="sc-label">我的收藏</div>
        </div>
      </div>

      <!-- ====== 个人资料编辑 ====== -->
      <div class="profile-list">
        <div class="section-title">个人资料</div>

        <div class="profile-row">
          <span class="label">头像</span>
          <div class="avatar-sm">
            {{ avatarChar() }}
          </div>
        </div>

        <div class="profile-row" @click="editNickname()">
          <span class="label">昵称</span>
          <span class="value">{{ nickname }}</span>
          <span class="arrow">›</span>
        </div>

        <div class="profile-row" @click="selectGender()">
          <span class="label">性别</span>
          <span class="value">{{ genderText }}</span>
          <span class="arrow">›</span>
        </div>

        <div
          class="profile-row"
          :class="{ 'no-click': !!authState.realName }"
          @click="bindRealName()"
        >
          <span class="label">姓名</span>
          <span class="value" :class="{ bound: !!authState.realName }">
            {{ authState.realName ? `已绑定：${authState.realName}` : '未绑定' }}
          </span>
          <span v-if="!authState.realName" class="arrow">›</span>
        </div>

        <div
          class="profile-row"
          :class="{ 'no-click': authState.phoneBound }"
          @click="bindPhone()"
        >
          <span class="label">手机号</span>
          <span class="value" :class="{ bound: authState.phoneBound }">
            {{ authState.phoneBound ? `已绑定：${authState.phoneMask}` : '未绑定' }}
          </span>
          <span v-if="!authState.phoneBound" class="arrow">›</span>
        </div>
      </div>

      <!-- ====== 功能入口 ====== -->
      <div class="profile-list">
        <div class="section-title">更多</div>
        <div class="profile-row" @click="router.push('/orders')">
          <span class="label">📋 全部订单</span>
          <span class="arrow">›</span>
        </div>
        <div class="profile-row" @click="router.push('/favorites')">
          <span class="label">⭐ 我的收藏</span>
          <span class="arrow">›</span>
        </div>
      </div>

      <!-- ====== 操作按钮 ====== -->
      <button class="profile-btn primary" @click="updateProfile()">更新信息</button>
      <button class="profile-btn outline" @click="handleLogout()">退出登录</button>

      <!-- 性别选择底部弹窗 -->
      <van-action-sheet
        v-model:show="showGenderSheet"
        :actions="genderOptions"
        title="选择性别"
        @select="onSelectGender"
      />
    </template>
  </div>
</template>

<style scoped>
.profile-page {
  min-height: 100vh;
  background: #F5F8FD;
  padding-bottom: 40px;
}

.loading-wrap {
  display: flex;
  justify-content: center;
  padding-top: 80px;
}

/* === User Info Card === */
.user-card {
  display: flex;
  align-items: center;
  gap: 14px;
  margin: 12px;
  padding: 20px 16px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 2px 10px rgba(74, 144, 217, 0.06);
}

.user-avatar {
  width: 56px;
  height: 56px;
  border-radius: 50%;
  background: linear-gradient(135deg, #5BA0F5, #4A90D9);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 24px;
  font-weight: 700;
  flex-shrink: 0;
}

.user-info {
  flex: 1;
}

.user-nick {
  font-size: 17px;
  font-weight: 700;
  color: #1A2233;
  margin-bottom: 4px;
}

.user-balance {
  font-size: 14px;
  color: #5A6A80;
}

.bal-amount {
  font-size: 20px;
  font-weight: 700;
  color: #4A90D9;
  margin-left: 2px;
}

/* === Shortcut Grid === */
.shortcut-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 10px;
  padding: 0 12px;
  margin-bottom: 12px;
}

.shortcut-item {
  position: relative;
  background: #fff;
  padding: 20px;
  border-radius: 14px;
  text-align: center;
  cursor: pointer;
  box-shadow: 0 2px 10px rgba(74, 144, 217, 0.06);
  transition: transform 0.2s, box-shadow 0.2s;
}
.shortcut-item:hover {
  transform: translateY(-2px);
  box-shadow: 0 6px 20px rgba(74, 144, 217, 0.12);
}

.sc-icon {
  width: 44px;
  height: 44px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
  margin: 0 auto 8px;
}

.sc-label {
  font-size: 14px;
  color: #5A6A80;
  font-weight: 500;
}

.sc-badge {
  position: absolute;
  top: 10px;
  right: 10px;
  background: #E84B3C;
  color: #fff;
  font-size: 11px;
  font-weight: 700;
  min-width: 18px;
  height: 18px;
  line-height: 18px;
  text-align: center;
  border-radius: 9px;
  padding: 0 5px;
}

/* === Profile List === */
.profile-list {
  margin: 12px;
  background: #fff;
  border-radius: 14px;
  box-shadow: 0 2px 10px rgba(74, 144, 217, 0.06);
  overflow: hidden;
}

.section-title {
  padding: 14px 16px 8px;
  font-size: 13px;
  color: #8F9CAA;
  font-weight: 600;
  letter-spacing: 0.5px;
}

.profile-row {
  display: flex;
  align-items: center;
  padding: 14px 16px;
  border-bottom: 1px solid #EBF2FD;
  cursor: pointer;
  transition: background 0.2s;
}
.profile-row:last-child {
  border-bottom: none;
}
.profile-row:hover {
  background: #F5F8FD;
}
.profile-row.no-click {
  cursor: default;
}
.profile-row.no-click:hover {
  background: transparent;
}

.label {
  font-size: 15px;
  color: #1A2233;
  flex: 1;
  font-weight: 500;
}

.value {
  font-size: 14px;
  color: #8F9CAA;
  margin-right: 6px;
}
.value.bound {
  color: #5A6A80;
}

.arrow {
  color: #C0C8D4;
  font-size: 18px;
}

/* Avatar */
.avatar-sm {
  width: 42px;
  height: 42px;
  border-radius: 50%;
  background: linear-gradient(135deg, #5BA0F5, #4A90D9);
  color: #fff;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
  font-weight: 700;
}

/* Buttons */
.profile-btn {
  display: block;
  width: calc(100% - 24px);
  margin: 12px 12px;
  padding: 14px;
  border: none;
  border-radius: 24px;
  font-size: 16px;
  font-weight: 700;
  cursor: pointer;
  transition: opacity 0.25s;
}
.profile-btn.primary {
  background: linear-gradient(135deg, #5BA0F5, #4A90D9);
  color: #fff;
}
.profile-btn.outline {
  background: #fff;
  color: #8F9CAA;
  border: 1px solid #DCE7F5;
}
.profile-btn:hover {
  opacity: 0.85;
}
</style>
