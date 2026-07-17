<script setup lang="ts">
import { ref, computed, onMounted, watch } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getOrderDetail, verifyOrder, approveRefund, rejectRefund, deleteOrder } from '@/api/order'
import { getDisplayStatus } from '@/types/order'
import type { AdminOrder } from '@/types/order'
import ShipDialog from '@/components/ShipDialog.vue'
import RejectRefundDialog from '@/components/RejectRefundDialog.vue'

const route = useRoute()
const router = useRouter()

// ====== 状态 ======
const order = ref<AdminOrder | null>(null)
const loading = ref(false)
const actionLoading = ref(false)
const shipDialogVisible = ref(false)
const rejectDialogVisible = ref(false)

const displayStatus = computed(() => {
  if (!order.value) return { label: '--', color: '#909399' }
  return getDisplayStatus(order.value)
})

// ====== 按钮显示逻辑 ======
const showVerifyBtn = computed(() =>
  order.value?.status === 'paid' && order.value?.deliveryType === 'pickup'
)
const showShipBtn = computed(() =>
  order.value?.status === 'paid' && order.value?.deliveryType === 'delivery'
)
const showRefundBtns = computed(() =>
  order.value?.status === 'refunding'
)
const showDeleteBtn = computed(() =>
  order.value && ['completed', 'cancelled', 'refunded'].includes(order.value.status)
)
const showLogisticsBtn = computed(() =>
  order.value?.status === 'shipped'
)

// ====== 数据获取 ======
async function fetchOrderDetail() {
  loading.value = true
  try {
    const orderId = Number(route.params.id)
    const res = await getOrderDetail(orderId)
    order.value = res.data
  } catch (err: any) {
    ElMessage.error(err.message || '订单不存在或已被删除')
    router.push('/orders')
  } finally {
    loading.value = false
  }
}

// ====== 操作处理 ======
async function handleVerify() {
  try {
    await ElMessageBox.confirm('确认核销该订单？核销后订单将变为已完成', '核销确认', {
      confirmButtonText: '确认核销',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch {
    return
  }

  actionLoading.value = true
  try {
    await verifyOrder(order.value!.id)
    ElMessage.success('核销成功')
    await fetchOrderDetail()
  } catch (err: any) {
    ElMessage.error(err.message || '核销失败')
  } finally {
    actionLoading.value = false
  }
}

/** 标记发货 */
function handleOpenShip() {
  shipDialogVisible.value = true
}

async function handleShip(data: { logisticsCompany: string; logisticsNo: string }) {
  actionLoading.value = true
  try {
    const { shipOrder } = await import('@/api/order')
    await shipOrder({
      orderId: order.value!.id,
      logisticsCompany: data.logisticsCompany,
      logisticsNo: data.logisticsNo,
    })
    ElMessage.success('发货成功')
    shipDialogVisible.value = false
    await fetchOrderDetail()
  } catch (err: any) {
    ElMessage.error(err.message || '发货失败')
  } finally {
    actionLoading.value = false
  }
}

/** 同意退款 */
async function handleApproveRefund() {
  try {
    await ElMessageBox.confirm('同意退款将原路退回，确认操作？', '退款确认', {
      confirmButtonText: '确认退款',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch {
    return
  }

  actionLoading.value = true
  try {
    await approveRefund(order.value!.id)
    ElMessage.success('退款成功')
    await fetchOrderDetail()
  } catch (err: any) {
    ElMessage.error(err.message || '退款失败')
  } finally {
    actionLoading.value = false
  }
}

/** 驳回退款 */
function handleOpenReject() {
  rejectDialogVisible.value = true
}

async function handleReject(reason: string) {
  actionLoading.value = true
  try {
    await rejectRefund(order.value!.id, reason)
    ElMessage.success('已驳回退款')
    rejectDialogVisible.value = false
    await fetchOrderDetail()
  } catch (err: any) {
    ElMessage.error(err.message || '驳回失败')
  } finally {
    actionLoading.value = false
  }
}

/** 软删除 */
async function handleDelete() {
  try {
    await ElMessageBox.confirm('确认删除该订单？删除后可在「已删除」Tab 中查看', '删除确认', {
      confirmButtonText: '确认删除',
      cancelButtonText: '取消',
      type: 'warning',
    })
  } catch {
    return
  }

  actionLoading.value = true
  try {
    await deleteOrder(order.value!.id)
    ElMessage.success('已删除')
    router.push('/orders')
  } catch (err: any) {
    ElMessage.error(err.message || '删除失败')
  } finally {
    actionLoading.value = false
  }
}

// ====== 工具函数 ======
function formatTime(time: string | null): string {
  if (!time) return '--'
  return time.replace('T', ' ').substring(0, 19)
}

function formatPhone(phone: string): string {
  if (!phone || phone.length < 7) return phone || '--'
  return phone.substring(0, 3) + '****' + phone.substring(phone.length - 4)
}

function goBack() {
  router.push('/orders')
}

// ====== 初始化 ======
onMounted(() => {
  fetchOrderDetail()
})

// 相同组件路由切换时重新加载
watch(() => route.params.id, () => {
  shipDialogVisible.value = false
  rejectDialogVisible.value = false
  fetchOrderDetail()
})
</script>

<template>
  <div class="order-detail-page" v-loading="loading">
    <!-- 返回按钮 -->
    <div class="back-row">
      <a class="back-link" @click="goBack">← 返回订单列表</a>
    </div>

    <template v-if="order">
      <!-- 标题 -->
      <div class="detail-header">
        <h2 class="order-no-title">订单号：{{ order.orderNo }}</h2>
        <span class="status-badge" :style="{ background: displayStatus.color }">
          {{ displayStatus.label }}
        </span>
      </div>

      <!-- 订单信息条（两列布局） -->
      <div class="info-card">
        <div class="info-grid">
          <div class="info-item">
            <span class="info-label">下单时间</span>
            <span class="info-value">{{ formatTime(order.createTime) }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">支付方式</span>
            <span class="info-value">{{ order.payMethod === 'balance' ? '余额支付' : order.payMethod === 'wechat' ? '微信支付' : order.payMethod || '--' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">付款时间</span>
            <span class="info-value">{{ formatTime(order.payTime) }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">配送方式</span>
            <span class="info-value">{{ order.deliveryType === 'delivery' ? '配送' : order.deliveryType === 'pickup' ? '自提' : '--' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">购买用户</span>
            <span class="info-value">{{ order.userName || formatPhone(order.receiverPhone) }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">订单状态</span>
            <span class="info-value">{{ displayStatus.label }}</span>
          </div>
        </div>
      </div>

      <!-- 商品明细表 -->
      <div class="section-card">
        <h3 class="section-title">商品明细</h3>
        <table class="product-table">
          <thead>
            <tr>
              <th>商品名称</th>
              <th>单价</th>
              <th>数量</th>
              <th>小计</th>
            </tr>
          </thead>
          <tbody>
            <tr>
              <td>
                <div class="product-cell">
                  <div class="product-thumb-sm">
                    <img
                      v-if="order.productImage"
                      :src="order.productImage"
                      :alt="order.productName"
                      @error="($event.target as HTMLImageElement).style.display='none'"
                    />
                    <span v-else>{{ order.productName?.charAt(0) || '品' }}</span>
                  </div>
                  <span>{{ order.productName }}</span>
                </div>
              </td>
              <td>¥{{ ((order.amount || 0) / (order.quantity || 1)).toFixed(2) }}</td>
              <td>×{{ order.quantity }}</td>
              <td class="amount-cell">¥{{ (order.amount || 0).toFixed(2) }}</td>
            </tr>
          </tbody>
        </table>
      </div>

      <!-- 收货信息 -->
      <div class="section-card">
        <h3 class="section-title">收货信息</h3>
        <div class="info-grid">
          <div class="info-item" v-if="order.receiverName">
            <span class="info-label">收货人</span>
            <span class="info-value">{{ order.receiverName }}</span>
          </div>
          <div class="info-item" v-if="order.receiverPhone">
            <span class="info-label">手机号</span>
            <span class="info-value">{{ formatPhone(order.receiverPhone) }}</span>
          </div>
          <div class="info-item" v-if="order.address">
            <span class="info-label">收货地址</span>
            <span class="info-value">{{ order.address }}</span>
          </div>
          <div class="info-item" v-if="order.pickupStore">
            <span class="info-label">取货门店</span>
            <span class="info-value">{{ order.pickupStore }}</span>
          </div>
        </div>
      </div>

      <!-- 物流信息（已发货时显示） -->
      <div class="section-card" v-if="order.shipTime">
        <h3 class="section-title">物流信息</h3>
        <div class="info-grid">
          <div class="info-item">
            <span class="info-label">物流公司</span>
            <span class="info-value">{{ order.logisticsCompany || '--' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">物流单号</span>
            <span class="info-value">{{ order.logisticsNo || '--' }}</span>
          </div>
          <div class="info-item">
            <span class="info-label">发货时间</span>
            <span class="info-value">{{ formatTime(order.shipTime) }}</span>
          </div>
        </div>
      </div>

      <!-- 费用信息卡片组 -->
      <div class="fee-cards">
        <div class="fee-card">
          <div class="fee-label">商品总额</div>
          <div class="fee-value">¥{{ (order.amount || 0).toFixed(2) }}</div>
        </div>
        <div class="fee-card">
          <div class="fee-label">配送费</div>
          <div class="fee-value">¥0.00</div>
        </div>
        <div class="fee-card">
          <div class="fee-label">已付款</div>
          <div class="fee-value fee-paid">¥{{ (order.amount || 0).toFixed(2) }}</div>
        </div>
        <div class="fee-card">
          <div class="fee-label">优惠券</div>
          <div class="fee-value">¥0.00</div>
        </div>
      </div>

      <!-- 应付款汇总 -->
      <div class="total-row">
        <span>应付款：</span>
        <span class="total-amount">¥{{ (order.amount || 0).toFixed(2) }}</span>
      </div>

      <!-- 退款信息（有退款相关数据时展示） -->
      <div class="section-card" v-if="order.refundReason || order.refundRejectReason">
        <h3 class="section-title">退款信息</h3>
        <div class="info-grid">
          <div class="info-item" v-if="order.refundReason">
            <span class="info-label">退款原因</span>
            <span class="info-value">{{ order.refundReason }}</span>
          </div>
          <div class="info-item" v-if="order.refundRejectReason">
            <span class="info-label">驳回原因</span>
            <span class="info-value" style="color:#e84545">{{ order.refundRejectReason }}</span>
          </div>
          <div class="info-item" v-if="order.refundTime">
            <span class="info-label">处理时间</span>
            <span class="info-value">{{ formatTime(order.refundTime) }}</span>
          </div>
        </div>
      </div>

      <!-- 底部操作按钮区 -->
      <div class="action-bar">
        <button
          v-if="showVerifyBtn"
          class="btn btn-primary"
          :disabled="actionLoading"
          @click="handleVerify"
        >
          {{ actionLoading ? '处理中...' : '核销' }}
        </button>
        <button
          v-if="showShipBtn"
          class="btn btn-primary"
          :disabled="actionLoading"
          @click="handleOpenShip"
        >
          标记发货
        </button>
        <button
          v-if="showLogisticsBtn && order.logisticsNo"
          class="btn btn-outline"
          @click="ElMessage.info('物流查询功能对接中')"
        >
          查看物流
        </button>
        <button
          v-if="showRefundBtns"
          class="btn btn-success"
          :disabled="actionLoading"
          @click="handleApproveRefund"
        >
          同意退款
        </button>
        <button
          v-if="showRefundBtns"
          class="btn btn-danger"
          :disabled="actionLoading"
          @click="handleOpenReject"
        >
          驳回退款
        </button>
        <button
          v-if="showDeleteBtn"
          class="btn btn-outline-danger"
          :disabled="actionLoading"
          @click="handleDelete"
        >
          删除订单
        </button>
      </div>
    </template>

    <!-- 子组件弹窗 -->
    <ShipDialog
      v-model:visible="shipDialogVisible"
      @confirm="handleShip"
    />
    <RejectRefundDialog
      v-model:visible="rejectDialogVisible"
      @confirm="handleReject"
    />
  </div>
</template>

<style scoped>
.order-detail-page {
  max-width: 820px;
}

/* ====== 返回行 ====== */
.back-row {
  margin-bottom: 16px;
}

.back-link {
  font-size: 13px;
  color: var(--primary, #2e8b57);
  cursor: pointer;
  text-decoration: none;
}

.back-link:hover {
  text-decoration: underline;
}

/* ====== 标题 ====== */
.detail-header {
  display: flex;
  align-items: center;
  gap: 16px;
  margin-bottom: 20px;
}

.order-no-title {
  font-size: 20px;
  font-weight: 700;
  color: var(--text, #1d2b3a);
  margin: 0;
}

.status-badge {
  padding: 5px 14px;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 600;
  color: #fff;
}

/* ====== 卡片通用 ====== */
.info-card, .section-card {
  background: var(--white, #fff);
  border-radius: 10px;
  border: 1px solid var(--border, #e4ecf3);
  padding: 18px 22px;
  margin-bottom: 16px;
}

.section-title {
  font-size: 15px;
  font-weight: 600;
  color: var(--text, #1d2b3a);
  margin: 0 0 14px 0;
  padding-bottom: 10px;
  border-bottom: 1px solid var(--border, #e4ecf3);
}

/* ====== 信息网格 ====== */
.info-grid {
  display: grid;
  grid-template-columns: 1fr 1fr;
  gap: 12px 24px;
}

.info-item {
  display: flex;
  flex-direction: column;
  gap: 2px;
}

.info-label {
  font-size: 12px;
  color: var(--text3, #9ab2c7);
}

.info-value {
  font-size: 14px;
  color: var(--text, #1d2b3a);
  font-weight: 500;
}

/* ====== 商品表格 ====== */
.product-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}

.product-table th {
  text-align: left;
  padding: 8px 0;
  font-size: 12px;
  font-weight: 600;
  color: var(--text2, #5c7b9a);
  border-bottom: 1px solid var(--border, #e4ecf3);
}

.product-table td {
  padding: 12px 0;
  border-bottom: 1px solid var(--border, #e4ecf3);
  color: var(--text, #1d2b3a);
}

.product-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.product-thumb-sm {
  width: 36px;
  height: 36px;
  border-radius: 6px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  overflow: hidden;
  flex-shrink: 0;
  font-size: 15px;
  font-weight: 700;
  color: var(--primary, #2e8b57);
}

.product-thumb-sm img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.amount-cell {
  font-weight: 700;
  color: #e84545;
}

/* ====== 费用卡片 ====== */
.fee-cards {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 12px;
  margin-bottom: 16px;
}

.fee-card {
  background: var(--white, #fff);
  border-radius: 10px;
  border: 1px solid var(--border, #e4ecf3);
  padding: 16px;
  text-align: center;
}

.fee-label {
  font-size: 12px;
  color: var(--text3, #9ab2c7);
  margin-bottom: 6px;
}

.fee-value {
  font-size: 18px;
  font-weight: 700;
  color: var(--text, #1d2b3a);
}

.fee-paid {
  color: var(--primary, #2e8b57);
}

/* ====== 应付款汇总 ====== */
.total-row {
  text-align: right;
  font-size: 14px;
  color: var(--text2, #5c7b9a);
  margin-bottom: 24px;
  padding-right: 4px;
}

.total-amount {
  font-size: 22px;
  font-weight: 700;
  color: #e84545;
}

/* ====== 操作按钮区 ====== */
.action-bar {
  display: flex;
  gap: 12px;
  padding: 20px 0;
  border-top: 1px solid var(--border, #e4ecf3);
}

.btn {
  padding: 10px 24px;
  border-radius: 8px;
  font-size: 14px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.2s;
  border: none;
}

.btn:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-primary {
  background: var(--primary, #2e8b57);
  color: #fff;
}

.btn-primary:hover:not(:disabled) { opacity: 0.9; }

.btn-success {
  background: #67c23a;
  color: #fff;
}

.btn-success:hover:not(:disabled) { opacity: 0.9; }

.btn-danger {
  background: var(--danger, #e84545);
  color: #fff;
}

.btn-danger:hover:not(:disabled) { opacity: 0.9; }

.btn-outline {
  background: #fff;
  color: var(--primary, #2e8b57);
  border: 1px solid var(--primary, #2e8b57);
}

.btn-outline:hover:not(:disabled) {
  background: var(--primary-light, #e8f5e9);
}

.btn-outline-danger {
  background: #fff;
  color: var(--danger, #e84545);
  border: 1px solid var(--danger, #e84545);
}

.btn-outline-danger:hover:not(:disabled) {
  background: var(--danger-light, #fff0f0);
}
</style>
