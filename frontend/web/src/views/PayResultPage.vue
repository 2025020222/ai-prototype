<template>
  <div class="page-pay-result">
    <!-- Status Icon -->
    <div class="result-body">
      <template v-if="status === 'success'">
        <div class="result-icon success">✓</div>
        <h2 class="result-title">支付成功</h2>
        <p class="result-desc" v-if="order">订单号: {{ order.orderNo }}</p>
      </template>

      <template v-else>
        <div class="result-icon fail">✕</div>
        <h2 class="result-title">支付失败</h2>
        <p class="result-desc">{{ failMsg || '请重试' }}</p>
      </template>

      <!-- Order Summary -->
      <div class="order-summary" v-if="order">
        <div class="summary-row">
          <span class="s-label">商品</span>
          <span class="s-value">{{ order.productName }}</span>
        </div>
        <div class="summary-row">
          <span class="s-label">金额</span>
          <span class="s-value price">¥{{ order.amount?.toFixed(2) }}</span>
        </div>
        <div class="summary-row">
          <span class="s-label">支付方式</span>
          <span class="s-value">{{ order.payMethod === 'balance' ? '余额支付' : '微信支付' }}</span>
        </div>
        <div class="summary-row">
          <span class="s-label">配送方式</span>
          <span class="s-value">{{ order.deliveryType === 'pickup' ? '自提' : '配送' }}</span>
        </div>
        <div class="summary-row" v-if="order.payTime">
          <span class="s-label">支付时间</span>
          <span class="s-value">{{ formatTime(order.payTime) }}</span>
        </div>
      </div>
    </div>

    <!-- Actions -->
    <div class="result-actions">
      <button class="btn-outline" @click="goOrderList">查看订单</button>
      <button class="btn-primary" @click="goHome">返回首页</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { orderApi } from '../api/order'
import type { OrderVO } from '../types/product'

const route = useRoute()
const router = useRouter()

const status = ref<string>((route.query.status as string) || 'success')
const failMsg = ref<string>((route.query.failMsg as string) || '')
const order = ref<OrderVO | null>(null)
const orderId = Number(route.query.orderId)

function formatTime(t: string) {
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

function goHome() {
  router.push('/')
}

function goOrderList() {
  router.push('/orders')
}

onMounted(async () => {
  if (orderId && !isNaN(orderId)) {
    try {
      const res = await orderApi.getOrderDetail(orderId)
      order.value = res.data
      if (res.data.status === 'paid') {
        status.value = 'success'
      }
    } catch (e) {
      // ignore - just show the status from query
    }
  }
})
</script>

<style scoped>
.page-pay-result {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: var(--primary-bg, #f5f8fd);
  padding: 40px 20px 20px;
}

.result-body {
  flex: 1;
  text-align: center;
  padding-top: 40px;
}

.result-icon {
  width: 80px;
  height: 80px;
  border-radius: 50%;
  display: inline-flex;
  align-items: center;
  justify-content: center;
  font-size: 40px;
  font-weight: 700;
  margin-bottom: 16px;
}
.result-icon.success {
  background: #e8f8e8;
  color: #52c41a;
  border: 3px solid #52c41a;
}
.result-icon.fail {
  background: #fff0f0;
  color: #e84b3c;
  border: 3px solid #e84b3c;
}

.result-title {
  font-size: 22px;
  font-weight: 700;
  margin-bottom: 8px;
}
.result-desc {
  font-size: 14px;
  color: var(--text-secondary, #5a6a80);
  margin-bottom: 24px;
}

/* Order Summary */
.order-summary {
  background: var(--white);
  border-radius: var(--radius-md, 14px);
  padding: 16px;
  margin: 0 auto;
  max-width: 360px;
  box-shadow: var(--shadow-sm);
  text-align: left;
}
.summary-row {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 10px 0;
  border-bottom: 1px solid var(--border, #dce7f5);
}
.summary-row:last-child { border-bottom: none; }
.s-label {
  font-size: 13px;
  color: var(--text-muted, #8f9caa);
}
.s-value {
  font-size: 14px;
  font-weight: 500;
}
.s-value.price {
  color: var(--price, #e84b3c);
  font-weight: 700;
  font-size: 16px;
}

/* Actions */
.result-actions {
  display: flex;
  gap: 12px;
  padding: 24px 16px;
  padding-bottom: max(24px, env(safe-area-inset-bottom));
}
.result-actions button {
  flex: 1;
  padding: 14px;
  border-radius: 24px;
  font-size: 15px;
  font-weight: 600;
  cursor: pointer;
  border: none;
}
.btn-outline {
  background: var(--white);
  color: var(--primary, #4a90d9);
  border: 1.5px solid var(--primary, #4a90d9) !important;
}
.btn-primary {
  background: linear-gradient(135deg, #5ba0f5, #4a90d9);
  color: #fff;
}
</style>
