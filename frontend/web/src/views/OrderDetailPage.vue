<template>
  <div class="page-detail">
    <!-- NavBar -->
    <div class="nav-bar">
      <span class="back-btn" @click="$router.back()">←</span>
      <span class="title">订单详情</span>
    </div>

    <!-- Loading -->
    <div v-if="loading" class="loading-state">
      <van-loading size="24" color="#4A90D9" />
      <p>加载中...</p>
    </div>

    <!-- Error -->
    <div v-else-if="error" class="empty-state">
      <div class="empty-icon">⚠️</div>
      <p>{{ error }}</p>
      <button class="go-back" @click="$router.back()">返回</button>
    </div>

    <!-- Detail Content -->
    <div v-else-if="order" class="detail-content">
      <!-- Status Banner -->
      <div class="status-banner" :style="{ background: statusInfo.bg }">
        <div class="status-icon">{{ statusIcon }}</div>
        <div class="status-text" :style="{ color: statusInfo.color }">{{ statusInfo.label }}</div>
        <div class="status-sub">{{ statusSubText }}</div>
      </div>

      <!-- Order Info Card -->
      <div class="info-card">
        <div class="info-title">订单信息</div>
        <div class="info-row">
          <span class="info-label">订单编号</span>
          <span class="info-value mono">{{ order.orderNo }}</span>
        </div>
        <div class="info-row">
          <span class="info-label">下单时间</span>
          <span class="info-value">{{ formatFullTime(order.createTime) }}</span>
        </div>
        <div class="info-row" v-if="order.payTime">
          <span class="info-label">支付时间</span>
          <span class="info-value">{{ formatFullTime(order.payTime) }}</span>
        </div>
        <div class="info-row" v-if="order.cancelTime">
          <span class="info-label">取消时间</span>
          <span class="info-value">{{ formatFullTime(order.cancelTime) }}</span>
        </div>
        <div class="info-row">
          <span class="info-label">配送方式</span>
          <span class="info-value">{{ deliveryLabel(order.deliveryType) }}</span>
        </div>
        <div class="info-row" v-if="order.payMethod">
          <span class="info-label">支付方式</span>
          <span class="info-value">{{ order.payMethod === 'balance' ? '余额支付' : '微信支付' }}</span>
        </div>
      </div>

      <!-- Product Card -->
      <div class="info-card">
        <div class="info-title">商品信息</div>
        <div class="product-row">
          <img
            :src="order.productImage"
            :alt="order.productName"
            class="product-img"
            @error="onImgError"
          />
          <div class="product-info">
            <div class="product-name">{{ order.productName }}</div>
            <div class="product-qty">x{{ order.quantity }}</div>
          </div>
          <div class="product-price">¥{{ order.amount?.toFixed(2) }}</div>
        </div>
      </div>

      <!-- Amount Card -->
      <div class="info-card">
        <div class="info-title">金额明细</div>
        <div class="info-row">
          <span class="info-label">商品金额</span>
          <span class="info-value">¥{{ order.amount?.toFixed(2) }}</span>
        </div>
        <div class="info-row total-row">
          <span class="info-label">实付金额</span>
          <span class="info-value price">¥{{ order.amount?.toFixed(2) }}</span>
        </div>
      </div>

      <!-- Pickup Hint -->
      <div
        class="pickup-card"
        v-if="order.status === 'paid' && order.deliveryType === 'pickup'"
      >
        📍 待自提，请携带订单号 <strong>{{ order.orderNo }}</strong> 到店核销
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { orderApi } from '../api/order'
import { authState } from '../stores/auth'
import { ORDER_STATUS_MAP, DELIVERY_TYPE_MAP } from '../types/product'
import type { OrderVO } from '../types/product'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const error = ref('')
const order = ref<OrderVO | null>(null)

const statusInfo = computed(() => {
  if (!order.value) return { label: '', color: '#999', bg: '#f5f5f5' }
  return ORDER_STATUS_MAP[order.value.status] || { label: order.value.status, color: '#999', bg: '#f5f5f5' }
})

const statusIcon = computed(() => {
  if (!order.value) return '📋'
  const map: Record<string, string> = {
    pending: '⏳',
    paid: '✅',
    shipped: '📦',
    completed: '🏁',
    cancelled: '❌',
  }
  return map[order.value.status] || '📋'
})

const statusSubText = computed(() => {
  if (!order.value) return ''
  if (order.value.status === 'pending') return '等待付款，超时订单将自动取消'
  if (order.value.status === 'paid' && order.value.deliveryType === 'delivery') return '已支付，等待商家发货'
  if (order.value.status === 'paid' && order.value.deliveryType === 'pickup') return '已支付，请到店自提'
  if (order.value.status === 'shipped') return '商品正在配送中'
  if (order.value.status === 'completed') return '订单已完成'
  if (order.value.status === 'cancelled') return '订单已取消'
  return ''
})

function deliveryLabel(type: string): string {
  return DELIVERY_TYPE_MAP[type] || type
}

function formatFullTime(t: string | null) {
  if (!t) return ''
  return new Date(t).toLocaleString('zh-CN', {
    year: 'numeric',
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
    second: '2-digit',
  })
}

function onImgError(e: Event) {
  const img = e.target as HTMLImageElement
  img.src =
    'data:image/svg+xml,' +
    encodeURIComponent(
      '<svg xmlns="http://www.w3.org/2000/svg" width="60" height="60">' +
        '<rect fill="#f0f0f0" width="60" height="60" rx="8"/>' +
        '<text x="30" y="34" text-anchor="middle" fill="#999" font-size="10">商品</text></svg>'
    )
}

async function fetchDetail() {
  loading.value = true
  error.value = ''
  try {
    const id = Number(route.params.id)
    if (!id || isNaN(id)) {
      error.value = '订单不存在'
      return
    }
    const res = await orderApi.getOrderDetail(id)
    if (!res.data) {
      error.value = '订单不存在'
      return
    }
    order.value = res.data
  } catch (e: any) {
    error.value = e.message || '网络异常，请稍后重试'
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  if (!authState.isLoggedIn) {
    showToast('请先登录')
    router.push('/login')
    return
  }
  fetchDetail()
})
</script>

<style scoped>
.page-detail {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: var(--primary-bg, #f5f8fd);
}

/* NavBar */
.nav-bar {
  height: 48px;
  background: linear-gradient(135deg, #5ba0f5, #4a90d9);
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  position: relative;
  padding: 0 16px;
  box-shadow: 0 2px 8px rgba(74, 144, 217, 0.15);
}
.nav-bar .title { color: #fff; font-size: 17px; font-weight: 700; }
.nav-bar .back-btn {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  width: 32px; height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  cursor: pointer;
  border-radius: 50%;
  font-size: 20px;
}

/* Status Banner */
.status-banner {
  margin: 16px;
  padding: 24px;
  border-radius: 14px;
  text-align: center;
}
.status-icon { font-size: 40px; margin-bottom: 8px; }
.status-text { font-size: 20px; font-weight: 700; margin-bottom: 4px; }
.status-sub { font-size: 13px; color: #8f9caa; }

/* Info Card */
.info-card {
  margin: 0 16px 12px;
  background: #fff;
  border-radius: 14px;
  padding: 16px;
  box-shadow: 0 2px 8px rgba(74, 144, 217, 0.05);
}
.info-title {
  font-size: 15px;
  font-weight: 600;
  color: #1a2233;
  margin-bottom: 12px;
  padding-bottom: 8px;
  border-bottom: 1px solid #dce7f5;
}
.info-row {
  display: flex;
  justify-content: space-between;
  padding: 6px 0;
  font-size: 13px;
}
.info-label { color: #8f9caa; }
.info-value { color: #5a6a80; }
.info-value.mono { font-family: monospace; font-size: 12px; }
.total-row { border-top: 1px dashed #dce7f5; margin-top: 6px; padding-top: 10px; }
.total-row .info-label { font-weight: 600; color: #1a2233; }
.info-value.price { font-size: 18px; font-weight: 700; color: #e84b3c; }

/* Product */
.product-row {
  display: flex;
  align-items: center;
  gap: 10px;
}
.product-img {
  width: 60px; height: 60px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}
.product-info { flex: 1; min-width: 0; }
.product-name {
  font-size: 14px;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.product-qty { font-size: 12px; color: #8f9caa; margin-top: 2px; }
.product-price { font-size: 16px; font-weight: 700; color: #e84b3c; flex-shrink: 0; }

/* Pickup Card */
.pickup-card {
  margin: 0 16px 12px;
  padding: 14px;
  background: #f0faf0;
  border-radius: 12px;
  font-size: 13px;
  color: #4caf50;
  text-align: center;
}

/* Loading */
.loading-state {
  text-align: center;
  padding: 80px 20px;
  color: #8f9caa;
}
.loading-state p { margin-top: 8px; }

/* Empty */
.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: #8f9caa;
}
.empty-icon { font-size: 48px; margin-bottom: 12px; }
.go-back {
  margin-top: 12px;
  padding: 8px 24px;
  border: 1px solid #4a90d9;
  border-radius: 20px;
  background: #fff;
  color: #4a90d9;
  font-size: 14px;
  cursor: pointer;
}
</style>
