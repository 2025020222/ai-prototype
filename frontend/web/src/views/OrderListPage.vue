<template>
  <div class="page-orders">
    <!-- NavBar -->
    <div class="nav-bar">
      <span class="back-btn" @click="$router.push('/')">←</span>
      <span class="title">我的订单</span>
    </div>

    <!-- Status Tabs — PRD: 全部 / 待付款 / 已付款 -->
    <div class="status-tabs">
      <div
        v-for="tab in tabs"
        :key="tab.key"
        class="tab"
        :class="{ active: currentTab === tab.key }"
        @click="switchTab(tab.key)"
      >
        {{ tab.label }}
      </div>
    </div>

    <!-- Orders List -->
    <div class="order-list" v-if="!loading && orders.length > 0">
      <div
        v-for="order in orders"
        :key="order.id"
        class="order-card"
      >
        <!-- Order Header: 订单号 + 状态标签 -->
        <div class="order-header" @click="goDetail(order)">
          <span class="order-no">订单号: {{ order.orderNo?.slice(-10) }}</span>
          <span
            class="order-status-badge"
            :style="statusBadgeStyle(order.status)"
          >
            {{ statusLabel(order.status) }}
          </span>
        </div>

        <!-- Order Body: 商品信息 -->
        <div class="order-body" @click="goDetail(order)">
          <img
            :src="order.productImage"
            :alt="order.productName"
            class="order-img"
            @error="onImgError"
          />
          <div class="order-info">
            <div class="order-name">{{ order.productName }}</div>
            <div class="order-meta">
              <span>x{{ order.quantity }}</span>
              <span class="sep">|</span>
              <span>{{ deliveryLabel(order.deliveryType) }}</span>
            </div>
            <div class="order-time">{{ formatTime(order.createTime) }}</div>
          </div>
          <div class="order-price">¥{{ order.amount?.toFixed(2) }}</div>
        </div>

        <!-- Pickup Hint: paid + pickup -->
        <div
          class="pickup-hint"
          v-if="order.status === 'paid' && order.deliveryType === 'pickup'"
        >
          📍 待自提，请携带订单号到店核销
        </div>

        <!-- Pending actions: 取消订单 + 去支付 -->
        <div class="order-actions" v-if="order.status === 'pending'">
          <button class="btn-outline" @click.stop="handleCancel(order)">取消订单</button>
          <button class="btn-primary" @click.stop="goPay(order)">去支付</button>
        </div>

        <!-- Shipped actions: 查看物流 + 确认收货 -->
        <div class="order-actions" v-if="order.status === 'shipped' && order.deliveryType === 'delivery'">
          <button class="btn-outline" @click.stop="handleLogistics(order)">查看物流</button>
          <button class="btn-primary" @click.stop="handleConfirm(order)">确认收货</button>
        </div>

        <!-- Shipped + pickup: only logistics hint (should not normally happen, but handle gracefully) -->
        <div class="order-actions" v-if="order.status === 'shipped' && order.deliveryType === 'pickup'">
          <button class="btn-outline" @click.stop="handleLogistics(order)">查看物流</button>
        </div>
      </div>
    </div>

    <!-- Empty -->
    <div v-else-if="!loading && orders.length === 0" class="empty-state">
      <div class="empty-icon">📋</div>
      <p>暂无相关订单</p>
      <button class="go-shop" @click="$router.push('/')">去逛逛</button>
    </div>

    <!-- Loading -->
    <div v-if="loading" class="loading-state">
      <van-loading size="24" color="#4A90D9" />
      <p>加载中...</p>
    </div>

    <!-- Load More -->
    <div class="load-more" v-if="hasMore && !loading">
      <button class="load-more-btn" @click="loadMore">加载更多</button>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { showToast, showConfirmDialog } from 'vant'
import { orderApi } from '../api/order'
import { authState } from '../stores/auth'
import { ORDER_STATUS_MAP, DELIVERY_TYPE_MAP } from '../types/product'
import type { OrderVO } from '../types/product'

const router = useRouter()
const route = useRoute()

// ============ Tabs ============
const tabs = [
  { key: 'all', label: '全部' },
  { key: 'pending', label: '待付款' },
  { key: 'paid', label: '已付款' },
]

const currentTab = ref('all')

/**
 * Tab → 后端 status 参数映射
 * - 全部: 不传 status
 * - 待付款: status=pending
 * - 已付款: status=paid,shipped,completed（PRD 定义：已付款含 paid+shipped+completed）
 */
function getStatusParam(): string | undefined {
  if (currentTab.value === 'all') return undefined
  if (currentTab.value === 'pending') return 'pending'
  if (currentTab.value === 'paid') return 'paid,shipped,completed'
  return undefined
}

// ============ Data ============
const loading = ref(false)
const orders = ref<OrderVO[]>([])
const page = ref(1)
const total = ref(0)
const pageSize = 20

const hasMore = computed(() => orders.value.length < total.value)

// ============ Status helpers ============
function statusLabel(status: string): string {
  return ORDER_STATUS_MAP[status]?.label || status
}

function statusBadgeStyle(status: string) {
  const m = ORDER_STATUS_MAP[status]
  return {
    color: m?.color || '#999',
    background: m?.bg || '#f5f5f5',
  }
}

function deliveryLabel(type: string): string {
  return DELIVERY_TYPE_MAP[type] || type
}

// ============ Tab switch ============
function switchTab(key: string) {
  currentTab.value = key
  page.value = 1
  orders.value = []
  fetchOrders()
}

// ============ Fetch ============
async function fetchOrders() {
  loading.value = true
  try {
    const res = await orderApi.listOrders(getStatusParam(), page.value, pageSize)
    if (page.value === 1) {
      orders.value = res.data.records || []
    } else {
      orders.value = [...orders.value, ...(res.data.records || [])]
    }
    total.value = res.data.total || 0
  } catch (e: any) {
    showToast(e.message || '网络异常，请稍后重试')
  } finally {
    loading.value = false
  }
}

function loadMore() {
  page.value++
  fetchOrders()
}

// ============ Actions ============
function goDetail(order: OrderVO) {
  router.push({ name: 'order-detail', params: { id: order.id } })
}

function goPay(order: OrderVO) {
  router.push({ path: `/settle/${order.productId}`, query: { orderId: String(order.id) } })
}

/** 取消订单 — 二次确认后调用 */
async function handleCancel(order: OrderVO) {
  try {
    await showConfirmDialog({
      title: '取消订单',
      message: '确认取消该订单？取消后不可恢复。',
      confirmButtonText: '确认',
      cancelButtonText: '取消',
    })
  } catch {
    return // user cancelled
  }
  try {
    await orderApi.cancelOrder(order.id)
    showToast('订单已取消')
    page.value = 1
    orders.value = []
    fetchOrders()
  } catch (e: any) {
    showToast(e.message || '当前订单状态不支持取消')
  }
}

/** 确认收货 — 二次确认后调用 */
async function handleConfirm(order: OrderVO) {
  try {
    await showConfirmDialog({
      title: '确认收货',
      message: '确认已收到商品？',
      confirmButtonText: '确认',
      cancelButtonText: '取消',
    })
  } catch {
    return
  }
  try {
    await orderApi.confirmOrder(order.id)
    showToast('已确认收货')
    page.value = 1
    orders.value = []
    fetchOrders()
  } catch (e: any) {
    showToast(e.message || '当前订单状态不支持确认收货')
  }
}

/** 查看物流 — 一期占位提示 */
function handleLogistics(_order: OrderVO) {
  showToast('物流功能开发中，敬请期待')
}

// ============ Formatters ============
function formatTime(t: string) {
  if (!t) return ''
  return new Date(t).toLocaleString('zh-CN', {
    month: '2-digit',
    day: '2-digit',
    hour: '2-digit',
    minute: '2-digit',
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

// ============ Mount ============
onMounted(() => {
  if (!authState.isLoggedIn) {
    showToast('请先登录')
    router.push('/login')
    return
  }
  // 支持 ?tab=pending 等外部跳转定位
  const tabParam = route.query.tab as string | undefined
  if (tabParam && tabs.some(t => t.key === tabParam)) {
    currentTab.value = tabParam
  }
  fetchOrders()
})
</script>

<style scoped>
.page-orders {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: var(--primary-bg, #f5f8fd);
}

/* ===== NavBar ===== */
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

/* ===== Status Tabs ===== */
.status-tabs {
  display: flex;
  background: var(--white);
  padding: 0;
  border-bottom: 1px solid var(--border, #dce7f5);
  flex-shrink: 0;
}
.status-tabs .tab {
  flex: 1;
  text-align: center;
  padding: 12px 0;
  font-size: 14px;
  color: var(--text-muted, #8f9caa);
  cursor: pointer;
  position: relative;
  transition: 0.2s;
}
.status-tabs .tab.active {
  color: var(--primary, #4a90d9);
  font-weight: 600;
}
.status-tabs .tab.active::after {
  content: '';
  position: absolute;
  bottom: 0;
  left: 50%;
  transform: translateX(-50%);
  width: 24px;
  height: 3px;
  background: var(--primary, #4a90d9);
  border-radius: 2px;
}

/* ===== Order List ===== */
.order-list {
  flex: 1;
  overflow-y: auto;
  padding: 12px;
}

/* ===== Order Card ===== */
.order-card {
  background: var(--white);
  border-radius: 14px;
  padding: 12px;
  margin-bottom: 10px;
  box-shadow: 0 2px 8px rgba(74, 144, 217, 0.05);
}

/* Header */
.order-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding-bottom: 8px;
  border-bottom: 1px dashed var(--border, #dce7f5);
  cursor: pointer;
}
.order-no { font-size: 12px; color: var(--text-muted, #8f9caa); }

/* Status Badge */
.order-status-badge {
  font-size: 12px;
  font-weight: 600;
  padding: 2px 10px;
  border-radius: 10px;
  white-space: nowrap;
}

/* Body */
.order-body {
  display: flex;
  align-items: center;
  padding: 10px 0;
  gap: 10px;
  cursor: pointer;
}
.order-img {
  width: 60px; height: 60px;
  border-radius: 8px;
  object-fit: cover;
  flex-shrink: 0;
}
.order-info { flex: 1; min-width: 0; }
.order-name {
  font-size: 14px;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}
.order-meta {
  font-size: 12px;
  color: var(--text-muted, #8f9caa);
  margin: 2px 0;
}
.sep { margin: 0 6px; }
.order-time { font-size: 11px; color: var(--text-muted, #8f9caa); }
.order-price {
  font-size: 16px;
  font-weight: 700;
  color: #e84b3c;
  flex-shrink: 0;
}

/* Pickup Hint */
.pickup-hint {
  padding: 8px 12px;
  margin-top: 4px;
  background: #f0faf0;
  border-radius: 8px;
  font-size: 12px;
  color: #4caf50;
  text-align: center;
}

/* ===== Action Buttons ===== */
.order-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
  padding-top: 8px;
  border-top: 1px solid var(--border, #dce7f5);
}
.btn-outline {
  padding: 6px 16px;
  border: 1px solid var(--border, #dce7f5);
  border-radius: 18px;
  background: var(--white);
  font-size: 13px;
  color: var(--text-secondary, #5a6a80);
  cursor: pointer;
  transition: 0.2s;
}
.btn-outline:active { background: #f5f5f5; }
.btn-primary {
  padding: 6px 18px;
  border: none;
  border-radius: 18px;
  background: linear-gradient(135deg, #5ba0f5, #4a90d9);
  color: #fff;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: 0.2s;
}
.btn-primary:active { opacity: 0.85; }

/* ===== Empty ===== */
.empty-state {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  color: var(--text-muted, #8f9caa);
  gap: 8px;
}
.empty-icon { font-size: 48px; }
.go-shop {
  margin-top: 12px;
  padding: 10px 28px;
  border: 1px solid var(--primary, #4a90d9);
  border-radius: 20px;
  background: #fff;
  color: var(--primary, #4a90d9);
  font-size: 14px;
  cursor: pointer;
}

/* ===== Loading ===== */
.loading-state {
  text-align: center;
  padding: 60px 20px;
  color: var(--text-muted, #8f9caa);
}
.loading-state p { margin-top: 8px; }

/* ===== Load More ===== */
.load-more { text-align: center; padding: 12px; }
.load-more-btn {
  padding: 8px 24px;
  border: 1px solid var(--border, #dce7f5);
  border-radius: 20px;
  background: var(--white);
  color: var(--primary, #4a90d9);
  font-size: 13px;
  cursor: pointer;
}
</style>
