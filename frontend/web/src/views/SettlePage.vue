<template>
  <div class="page-settle">
    <!-- NavBar -->
    <div class="nav-bar">
      <span class="back-btn" @click="goBack">←</span>
      <span class="title">{{ createdOrder ? '继续支付' : '确认订单' }}</span>
    </div>

    <!-- Content -->
    <div v-if="loading" class="loading-state">
      <van-loading size="24" color="#4A90D9" />
      <p>加载中...</p>
    </div>

    <div v-else-if="error" class="empty-state">
      <div class="empty-icon">⚠️</div>
      <p>{{ error }}</p>
      <button class="retry-btn" @click="fetchProduct">重新加载</button>
    </div>

    <template v-else-if="product">
      <div class="main-content">
        <!-- Phase 0: show product info + delivery type -->
        <div class="settle-card">
          <img
            :src="product.mainImage"
            :alt="product.name"
            @error="onImgError"
          />
          <div class="settle-info">
            <div class="name">{{ product.name }}</div>
            <div class="price">¥{{ product.price.toFixed(2) }}</div>
            <div class="settle-qty">数量: x1</div>
          </div>
        </div>

        <!-- Delivery Type Selection -->
        <div class="section-title">配送方式</div>
        <div class="delivery-methods">
          <div
            class="delivery-method"
            :class="{ active: deliveryType === 'delivery' }"
            @click="deliveryType = 'delivery'"
          >
            <span class="dm-icon">🚚</span>
            <span class="dm-label">配送</span>
            <span class="dm-radio" :class="{ checked: deliveryType === 'delivery' }"></span>
          </div>
          <div
            class="delivery-method"
            :class="{ active: deliveryType === 'pickup' }"
            @click="deliveryType = 'pickup'"
          >
            <span class="dm-icon">📍</span>
            <span class="dm-label">自提</span>
            <span class="dm-radio" :class="{ checked: deliveryType === 'pickup' }"></span>
          </div>
        </div>

        <!-- Payment Methods (shown after order created) -->
        <template v-if="createdOrder">
          <div class="section-title">选择支付方式</div>
          <div class="pay-methods">
            <!-- Balance Pay -->
            <div
              class="pay-method"
              :class="{ disabled: !balanceEnough }"
              @click="selectPay('balance')"
            >
              <div class="pay-icon" style="background: #fff8e8;">💰</div>
              <div class="pay-label">余额支付</div>
              <div class="pay-balance">余额: ¥{{ userBalance.toFixed(2) }}</div>
              <div
                class="radio"
                :class="{ checked: payMethod === 'balance' && balanceEnough }"
              ></div>
            </div>

            <!-- WeChat Pay -->
            <div
              class="pay-method"
              @click="selectPay('wechat')"
            >
              <div class="pay-icon" style="background: #e0eefe;">💚</div>
              <div class="pay-label">微信支付</div>
              <div class="radio" :class="{ checked: payMethod === 'wechat' }"></div>
            </div>
          </div>

          <!-- Timeout countdown -->
          <div class="timeout-hint" v-if="remainSeconds > 0">
            ⏱ 请在
            <span class="time-num">{{ formatRemain }}</span>
            内完成支付，超时订单将自动取消
          </div>
        </template>
      </div>

      <!-- Bottom Bar -->
      <div class="settle-bottom" v-if="product">
        <!-- Phase 1: 先下单 -->
        <template v-if="!createdOrder">
          <div class="total">
            应付款金额:
            <span class="amount">¥{{ product.price.toFixed(2) }}</span>
          </div>
          <button class="pay-now" @click="doCreateOrder" :disabled="creating">
            {{ creating ? '提交中...' : '提交订单' }}
          </button>
        </template>
        <!-- Phase 2: 去支付 -->
        <template v-else>
          <div class="total">
            订单 {{ createdOrder.orderNo?.slice(-6) }}:
            <span class="amount">¥{{ createdOrder.amount?.toFixed(2) }}</span>
          </div>
          <button class="pay-now" @click="showConfirmModal = true" :disabled="paying">
            立即支付
          </button>
        </template>
      </div>
    </template>

    <!-- Payment Confirm Modal -->
    <van-overlay :show="showConfirmModal" @click="showConfirmModal = false">
      <div class="confirm-modal" @click.stop>
        <div class="confirm-header">
          <h3>确认支付</h3>
          <button class="modal-close" @click="showConfirmModal = false">✕</button>
        </div>
        <div class="confirm-body">
          <p class="confirm-msg">确认支付 ¥{{ createdOrder?.amount?.toFixed(2) }}？</p>
          <p class="confirm-method">
            支付方式：{{ payMethod === 'balance' ? '余额支付' : '微信支付' }}
          </p>
          <div class="confirm-actions">
            <button class="btn-cancel" @click="showConfirmModal = false">取消</button>
            <button class="btn-confirm" @click="doPay" :disabled="paying">
              {{ paying ? '支付中...' : '确认' }}
            </button>
          </div>
        </div>
      </div>
    </van-overlay>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast } from 'vant'
import { productApi } from '../api/product'
import { orderApi } from '../api/order'
import { authState } from '../stores/auth'
import type { ProductDetail, OrderVO } from '../types/product'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const creating = ref(false)
const paying = ref(false)
const error = ref('')
const product = ref<ProductDetail | null>(null)

// Two-phase state
const createdOrder = ref<OrderVO | null>(null)
const payMethod = ref('wechat')
const deliveryType = ref('delivery')
const showConfirmModal = ref(false)

const userBalance = computed(() => authState.balance || 0)

const balanceEnough = computed(() => {
  if (!product.value) return false
  return userBalance.value >= product.value.price
})

// Countdown
const expireTime = computed(() => {
  return createdOrder.value?.expireTime ? new Date(createdOrder.value.expireTime) : null
})
const nowRef = ref(Date.now())
const remainSeconds = computed(() => {
  if (!expireTime.value) return 0
  return Math.max(0, Math.floor((expireTime.value.getTime() - nowRef.value) / 1000))
})
const formatRemain = computed(() => {
  const s = remainSeconds.value
  const m = Math.floor(s / 60)
  const sec = s % 60
  return `${m}分${sec.toString().padStart(2, '0')}秒`
})

let countdownTimer: ReturnType<typeof setInterval> | null = null

function startCountdown() {
  stopCountdown()
  countdownTimer = setInterval(() => {
    nowRef.value = Date.now()
    if (remainSeconds.value <= 0) {
      stopCountdown()
      showToast('订单已超时，请重新下单')
      setTimeout(() => goBack(), 1000)
    }
  }, 1000)
}

function stopCountdown() {
  if (countdownTimer) {
    clearInterval(countdownTimer)
    countdownTimer = null
  }
}

onUnmounted(stopCountdown)

function selectPay(method: string) {
  if (method === 'balance' && !balanceEnough.value) return
  payMethod.value = method
}

function goBack() {
  const id = route.params.id
  router.push('/detail/' + id)
}

// ==================== Phase 1: 创建订单（预扣库存） ====================

async function doCreateOrder() {
  if (!product.value || creating.value) return
  creating.value = true
  try {
    const res = await orderApi.createOrder({
      productId: product.value.id,
      quantity: 1,
      deliveryType: deliveryType.value,
    })
    createdOrder.value = res.data

    // Auto-select payment method
    if (balanceEnough.value) {
      payMethod.value = 'balance'
    } else {
      payMethod.value = 'wechat'
    }

    startCountdown()
    showToast('下单成功，请在15分钟内支付')
  } catch (e: any) {
    showToast(e.message || '下单失败，请重试')
  } finally {
    creating.value = false
  }
}

// ==================== Phase 2: 支付订单 ====================

async function doPay() {
  if (!createdOrder.value || paying.value) return
  paying.value = true
  try {
    const res = await orderApi.payOrder(createdOrder.value.id, {
      payMethod: payMethod.value,
    })
    showConfirmModal.value = false
    stopCountdown()

    // Update local balance if balance pay
    if (payMethod.value === 'balance' && product.value) {
      authState.balance = userBalance.value - product.value.price
    }

    // Navigate to payment result
    router.push({
      name: 'pay-result',
      query: {
        orderId: String(res.data.id),
        status: 'success',
      },
    })
  } catch (e: any) {
    showConfirmModal.value = false
    showToast(e.message || '支付失败，请重试')
  } finally {
    paying.value = false
  }
}

// ==================== Image fallback ====================

function onImgError(e: Event) {
  const img = e.target as HTMLImageElement
  if (img.dataset.retried) return
  img.dataset.retried = '1'
  img.src =
    'data:image/svg+xml,' +
    encodeURIComponent(
      '<svg xmlns="http://www.w3.org/2000/svg" width="80" height="80">' +
        '<rect fill="#f0f0f0" width="80" height="80" rx="10"/>' +
        '<text x="40" y="46" text-anchor="middle" fill="#999" font-size="12">图片</text></svg>'
    )
}

async function fetchProduct() {
  loading.value = true
  error.value = ''
  try {
    const id = Number(route.params.id)
    if (!id || isNaN(id)) {
      error.value = '商品不存在'
      return
    }
    const res = await productApi.getProductDetail(id)
    if (!res.data) {
      error.value = '商品不存在'
      return
    }
    if (res.data.stock <= 0) {
      error.value = '商品库存不足，下单失败'
      return
    }
    if (res.data.status === 0) {
      error.value = '该商品已下架'
      return
    }
    product.value = res.data

    // Check if we have an existing order to pay directly
    const existingOrderId = Number(route.query.orderId)
    if (existingOrderId && !isNaN(existingOrderId)) {
      await loadExistingOrder(existingOrderId)
    }
  } catch (e: any) {
    error.value = e.message || '网络异常，请稍后重试'
  } finally {
    loading.value = false
  }
}

/** Load existing pending order for direct payment */
async function loadExistingOrder(orderId: number) {
  try {
    const res = await orderApi.getOrderDetail(orderId)
    if (res.data && res.data.status === 'pending') {
      createdOrder.value = res.data
      deliveryType.value = res.data.deliveryType || 'delivery'
      if (balanceEnough.value) {
        payMethod.value = 'balance'
      } else {
        payMethod.value = 'wechat'
      }
      startCountdown()
    }
  } catch (e) {
    // ignore - just proceed with normal flow
  }
}

onMounted(() => {
  if (!authState.isLoggedIn) {
    showToast('请先登录')
    router.push('/login')
    return
  }
  fetchProduct()
})
</script>

<style scoped>
.page-settle {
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
.nav-bar .title {
  color: #fff;
  font-size: 17px;
  font-weight: 700;
}
.nav-bar .back-btn {
  position: absolute;
  left: 12px;
  top: 50%;
  transform: translateY(-50%);
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  color: #fff;
  cursor: pointer;
  border-radius: 50%;
  font-size: 20px;
}
.nav-bar .back-btn:hover {
  background: rgba(255, 255, 255, 0.15);
}

/* Content */
.main-content {
  flex: 1;
  overflow-y: auto;
}

/* Product Card */
.settle-card {
  margin: 12px;
  background: var(--white);
  border-radius: var(--radius-md, 14px);
  padding: 12px;
  display: flex;
  gap: 12px;
  align-items: center;
  box-shadow: var(--shadow-sm);
}
.settle-card img {
  width: 80px;
  height: 80px;
  border-radius: 10px;
  object-fit: cover;
  flex-shrink: 0;
}
.settle-info { flex: 1; }
.settle-info .name {
  font-size: 14px;
  font-weight: 600;
  margin-bottom: 4px;
}
.settle-info .price {
  font-size: 18px;
  font-weight: 700;
  color: var(--price, #e84b3c);
}
.settle-qty {
  color: var(--text-muted, #8f9caa);
  font-size: 13px;
  margin-top: 4px;
}

/* Section Title */
.section-title {
  padding: 12px 16px 4px;
  font-size: 13px;
  color: var(--text-muted, #8f9caa);
}

/* Delivery Methods */
.delivery-methods {
  margin: 0 12px;
  background: var(--white);
  border-radius: var(--radius-md, 14px);
  padding: 8px 0;
  box-shadow: var(--shadow-sm);
  display: flex;
}
.delivery-method {
  flex: 1;
  display: flex;
  align-items: center;
  justify-content: center;
  padding: 14px 16px;
  cursor: pointer;
  gap: 8px;
  border-radius: var(--radius-md, 14px);
  margin: 4px;
  transition: var(--transition);
}
.delivery-method.active {
  background: var(--primary-light, #ebf2fd);
}
.dm-icon { font-size: 20px; }
.dm-label {
  font-size: 14px;
  font-weight: 500;
}
.dm-radio {
  width: 18px;
  height: 18px;
  border-radius: 50%;
  border: 2px solid #ccc;
}
.dm-radio.checked {
  border-color: var(--primary, #4a90d9);
  background: var(--primary, #4a90d9);
  position: relative;
}
.dm-radio.checked::after {
  content: '✓';
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  color: #fff;
  font-size: 10px;
  font-weight: 700;
}

/* Payment Methods */
.pay-methods {
  margin: 0 12px;
  background: var(--white);
  border-radius: var(--radius-md, 14px);
  padding: 8px 0;
  box-shadow: var(--shadow-sm);
}
.pay-method {
  display: flex;
  align-items: center;
  padding: 14px 16px;
  cursor: pointer;
  border-bottom: 1px solid var(--border, #dce7f5);
  gap: 12px;
}
.pay-method:last-child { border-bottom: none; }
.pay-method.disabled { opacity: 0.5; pointer-events: none; }
.pay-icon {
  width: 36px;
  height: 36px;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 18px;
}
.pay-label { flex: 1; font-size: 14px; font-weight: 500; }
.pay-balance { font-size: 12px; color: var(--text-muted, #8f9caa); }
.radio {
  width: 22px;
  height: 22px;
  border-radius: 50%;
  border: 2px solid #ccc;
  display: flex;
  align-items: center;
  justify-content: center;
  transition: var(--transition);
  flex-shrink: 0;
}
.radio.checked {
  border-color: var(--primary, #4a90d9);
  background: var(--primary, #4a90d9);
}
.radio.checked::after {
  content: '✓';
  color: #fff;
  font-size: 13px;
  font-weight: 700;
}

/* Timeout hint */
.timeout-hint {
  margin: 12px 12px 0;
  padding: 10px 14px;
  background: #fff8e8;
  border-radius: 10px;
  font-size: 13px;
  color: #F0A030;
  text-align: center;
}
.time-num { font-weight: 700; color: #e88a20; }

/* Bottom Bar */
.settle-bottom {
  position: sticky;
  bottom: 0;
  background: var(--white);
  display: flex;
  align-items: center;
  padding: 12px 16px;
  padding-bottom: max(12px, env(safe-area-inset-bottom));
  border-top: 1px solid var(--border, #dce7f5);
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
  z-index: 50;
}
.settle-bottom .total {
  flex: 1;
  font-size: 13px;
  color: var(--text-secondary, #5a6a80);
}
.settle-bottom .total .amount {
  font-size: 22px;
  font-weight: 700;
  color: var(--price, #e84b3c);
  margin-left: 4px;
}
.pay-now {
  padding: 12px 32px;
  background: var(--price, #e84b3c);
  color: #fff;
  border: none;
  border-radius: 24px;
  font-size: 15px;
  font-weight: 700;
  cursor: pointer;
}
.pay-now:disabled { opacity: 0.6; }

/* Loading / Empty */
.loading-state {
  text-align: center;
  padding: 100px 20px;
  color: var(--text-muted, #8f9caa);
}
.loading-state p { margin-top: 8px; }
.empty-state {
  text-align: center;
  padding: 100px 20px;
  color: var(--text-muted, #8f9caa);
}
.empty-icon { font-size: 48px; margin-bottom: 12px; }
.retry-btn {
  margin-top: 16px;
  padding: 8px 24px;
  border: 1px solid var(--primary, #4a90d9);
  border-radius: 20px;
  background: #fff;
  color: var(--primary, #4a90d9);
  font-size: 14px;
  cursor: pointer;
}

/* Confirm Modal */
.confirm-modal {
  position: fixed;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  background: var(--white);
  border-radius: var(--radius-lg, 20px);
  width: 300px;
  max-width: 90vw;
  overflow: hidden;
  box-shadow: 0 8px 30px rgba(0, 0, 0, 0.12);
}
.confirm-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  border-bottom: 1px solid var(--border, #dce7f5);
}
.confirm-header h3 { font-size: 16px; font-weight: 700; }
.modal-close {
  width: 28px;
  height: 28px;
  border: none;
  background: var(--primary-light, #ebf2fd);
  border-radius: 50%;
  cursor: pointer;
  font-size: 16px;
  color: var(--primary, #4a90d9);
  display: flex;
  align-items: center;
  justify-content: center;
}
.confirm-body { padding: 16px; }
.confirm-msg {
  text-align: center;
  font-size: 15px;
  font-weight: 600;
  color: var(--text, #1a2233);
  margin-bottom: 8px;
}
.confirm-method {
  text-align: center;
  font-size: 13px;
  color: var(--text-secondary, #5a6a80);
  margin-bottom: 16px;
}
.confirm-actions { display: flex; gap: 10px; }
.btn-cancel {
  flex: 1;
  padding: 12px;
  border: 1px solid var(--border, #dce7f5);
  border-radius: 20px;
  background: var(--white);
  cursor: pointer;
  font-size: 14px;
  color: var(--text-secondary, #5a6a80);
}
.btn-confirm {
  flex: 1;
  padding: 12px;
  border: none;
  border-radius: 20px;
  background: var(--primary, #4a90d9);
  color: #fff;
  cursor: pointer;
  font-weight: 600;
  font-size: 14px;
}
.btn-confirm:disabled { opacity: 0.7; }
</style>
