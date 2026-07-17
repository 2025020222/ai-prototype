<script setup lang="ts">
import { ref, reactive, onMounted, watch } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage } from 'element-plus'
import { getOrderList } from '@/api/order'
import { getDisplayStatus } from '@/types/order'
import type { AdminOrder } from '@/types/order'

const router = useRouter()

// ====== 状态 ======
const orders = ref<AdminOrder[]>([])
const loading = ref(false)
const activeTab = ref('all')
const keyword = ref('')
const receiver = ref('')
const pagination = reactive({ page: 1, size: 20, total: 0, pages: 0 })

// ====== Tab 定义 ======
const tabs = [
  { key: 'all', label: '全部' },
  { key: 'pending', label: '待付款' },
  { key: 'delivery', label: '待发货' },
  { key: 'pickup', label: '待核销' },
  { key: 'shipped', label: '待收货' },
  { key: 'refunding', label: '退款中' },
  { key: 'deleted', label: '已删除' },
]

// ====== 获取数据 ======
async function fetchOrders() {
  loading.value = true
  try {
    const params: any = {
      page: pagination.page,
      size: pagination.size,
      keyword: keyword.value || undefined,
      receiver: receiver.value || undefined,
    }

    // Tab 映射为 API 参数
    switch (activeTab.value) {
      case 'all':
        params.deleted = 0
        break
      case 'pending':
        params.status = 'pending'
        params.deleted = 0
        break
      case 'delivery':
        params.status = 'paid'
        params.deliveryType = 'delivery'
        params.deleted = 0
        break
      case 'pickup':
        params.status = 'paid'
        params.deliveryType = 'pickup'
        params.deleted = 0
        break
      case 'shipped':
        params.status = 'shipped'
        params.deleted = 0
        break
      case 'refunding':
        params.status = 'refunding'
        params.deleted = 0
        break
      case 'deleted':
        params.deleted = 1
        break
    }

    const res = await getOrderList(params)
    orders.value = res.data.records
    pagination.total = res.data.total
    pagination.pages = res.data.pages
  } catch (err: any) {
    ElMessage.error(err.message || '加载订单列表失败')
    orders.value = []
  } finally {
    loading.value = false
  }
}

// ====== 事件处理 ======
function onTabClick(tabKey: string) {
  activeTab.value = tabKey
  pagination.page = 1
  fetchOrders()
}

function onSearch() {
  pagination.page = 1
  fetchOrders()
}

function onPageChange(page: number) {
  pagination.page = page
  fetchOrders()
}

function goDetail(orderId: number) {
  router.push(`/order/${orderId}`)
}

function formatPhone(phone: string): string {
  if (!phone || phone.length < 7) return phone || '--'
  return phone.substring(0, 3) + '****' + phone.substring(phone.length - 4)
}

function formatTime(time: string | null): string {
  if (!time) return '--'
  return time.replace('T', ' ').substring(0, 19)
}

// ====== 初始化 ======
onMounted(() => {
  fetchOrders()
})
</script>

<template>
  <div class="order-list-page">
    <!-- 搜索栏 -->
    <div class="search-bar">
      <input
        v-model="keyword"
        type="text"
        placeholder="订单号"
        class="search-input"
        @keyup.enter="onSearch"
      />
      <input
        v-model="receiver"
        type="text"
        placeholder="收货人"
        class="search-input"
        @keyup.enter="onSearch"
      />
      <button class="search-btn" @click="onSearch">🔍 搜索</button>
    </div>

    <!-- 状态 Tab -->
    <div class="status-tabs">
      <span
        v-for="tab in tabs"
        :key="tab.key"
        class="tab-item"
        :class="{ active: activeTab === tab.key }"
        @click="onTabClick(tab.key)"
      >
        {{ tab.label }}
      </span>
    </div>

    <!-- 订单卡片列表 -->
    <div v-loading="loading" class="order-cards">
      <template v-if="orders.length > 0">
        <div
          v-for="order in orders"
          :key="order.id"
          class="order-card"
        >
          <!-- 上半部：商品信息行 -->
          <div class="card-top">
            <div class="product-info">
              <div class="product-thumb" :title="order.productName">
                <img
                  v-if="order.productImage"
                  :src="order.productImage"
                  :alt="order.productName"
                  @error="($event.target as HTMLImageElement).style.display='none'"
                />
                <span v-if="!order.productImage" class="thumb-placeholder">
                  {{ order.productName?.charAt(0) || '品' }}
                </span>
              </div>
              <span class="product-name">{{ order.productName }}</span>
            </div>
            <div class="price-info">
              <span class="unit-price">¥{{ ((order.amount || 0) / (order.quantity || 1)).toFixed(2) }}</span>
              <span class="qty">×{{ order.quantity }}</span>
              <span class="actual-amount">¥{{ (order.amount || 0).toFixed(2) }}</span>
            </div>
            <div class="card-actions">
              <span class="status-tag" :style="{ background: getDisplayStatus(order).color }">
                {{ getDisplayStatus(order).label }}
              </span>
              <a class="view-link" @click="goDetail(order.id)">查看</a>
            </div>
          </div>

          <!-- 下半部：详细信息 -->
          <div class="card-bottom">
            <span>订单号：{{ order.orderNo }}</span>
            <span>下单时间：{{ formatTime(order.createTime) }}</span>
            <span>收货人：{{ order.receiverName || '--' }}</span>
            <span>手机：{{ formatPhone(order.receiverPhone) }}</span>
            <span v-if="order.pickupStore">取货门店：{{ order.pickupStore }}</span>
          </div>
        </div>
      </template>

      <!-- 空状态 -->
      <div v-else-if="!loading" class="empty-state">
        <div class="empty-icon">📋</div>
        <p>{{ activeTab === 'deleted' ? '暂无已删除订单' : '暂无订单' }}</p>
      </div>
    </div>

    <!-- 分页 -->
    <div v-if="pagination.total > 0" class="pagination-wrapper">
      <el-pagination
        :current-page="pagination.page"
        :page-size="pagination.size"
        :total="pagination.total"
        :page-sizes="[10, 20, 50]"
        layout="total, sizes, prev, pager, next"
        @current-change="onPageChange"
        @size-change="(s: number) => { pagination.size = s; pagination.page = 1; fetchOrders() }"
      />
    </div>
  </div>
</template>

<style scoped>
.order-list-page {
  max-width: 960px;
}

/* ====== 搜索栏 ====== */
.search-bar {
  display: flex;
  gap: 12px;
  margin-bottom: 16px;
  flex-wrap: wrap;
}

.search-input {
  height: 38px;
  padding: 0 14px;
  border: 1px solid var(--border, #e4ecf3);
  border-radius: 8px;
  font-size: 13px;
  color: var(--text, #1d2b3a);
  background: var(--white, #fff);
  outline: none;
  transition: border-color 0.2s;
  min-width: 180px;
}

.search-input:focus {
  border-color: var(--primary, #2e8b57);
}

.search-input::placeholder {
  color: var(--text3, #9ab2c7);
}

.search-btn {
  height: 38px;
  padding: 0 20px;
  background: var(--primary, #2e8b57);
  color: #fff;
  border: none;
  border-radius: 8px;
  font-size: 13px;
  cursor: pointer;
  transition: opacity 0.2s;
}

.search-btn:hover {
  opacity: 0.9;
}

/* ====== 状态 Tab ====== */
.status-tabs {
  display: flex;
  gap: 4px;
  margin-bottom: 20px;
  flex-wrap: wrap;
}

.tab-item {
  padding: 7px 18px;
  border-radius: 6px;
  font-size: 13px;
  color: var(--text2, #5c7b9a);
  background: transparent;
  cursor: pointer;
  transition: all 0.2s;
}

.tab-item:hover {
  background: var(--primary-light, #e8f5e9);
  color: var(--primary, #2e8b57);
}

.tab-item.active {
  background: var(--primary, #2e8b57);
  color: #fff;
  font-weight: 600;
}

/* ====== 订单卡片列表 ====== */
.order-cards {
  display: flex;
  flex-direction: column;
  gap: 12px;
  min-height: 200px;
}

.order-card {
  background: var(--white, #fff);
  border-radius: 10px;
  border: 1px solid var(--border, #e4ecf3);
  padding: 16px 20px;
  transition: box-shadow 0.2s;
}

.order-card:hover {
  box-shadow: 0 2px 12px rgba(0, 0, 0, 0.06);
}

/* 上半部 */
.card-top {
  display: flex;
  align-items: center;
  gap: 16px;
}

.product-info {
  flex: 1;
  display: flex;
  align-items: center;
  gap: 12px;
  min-width: 0;
}

.product-thumb {
  width: 42px;
  height: 42px;
  border-radius: 8px;
  background: #f5f7fa;
  display: flex;
  align-items: center;
  justify-content: center;
  flex-shrink: 0;
  overflow: hidden;
}

.product-thumb img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.thumb-placeholder {
  font-size: 18px;
  font-weight: 700;
  color: var(--primary, #2e8b57);
}

.product-name {
  font-size: 14px;
  font-weight: 500;
  color: var(--text, #1d2b3a);
  white-space: nowrap;
  overflow: hidden;
  text-overflow: ellipsis;
  max-width: 200px;
}

.price-info {
  display: flex;
  align-items: baseline;
  gap: 6px;
  flex-shrink: 0;
}

.unit-price {
  font-size: 12px;
  color: var(--text3, #9ab2c7);
}

.qty {
  font-size: 12px;
  color: var(--text2, #5c7b9a);
}

.actual-amount {
  font-size: 16px;
  font-weight: 700;
  color: #e84545;
}

.card-actions {
  display: flex;
  align-items: center;
  gap: 12px;
  flex-shrink: 0;
}

.status-tag {
  padding: 3px 10px;
  border-radius: 4px;
  font-size: 12px;
  color: #fff;
  font-weight: 500;
  white-space: nowrap;
}

.view-link {
  font-size: 13px;
  color: var(--primary, #2e8b57);
  cursor: pointer;
  text-decoration: none;
}

.view-link:hover {
  text-decoration: underline;
}

/* 下半部 */
.card-bottom {
  margin-top: 12px;
  padding-top: 12px;
  border-top: 1px solid var(--border, #e4ecf3);
  display: flex;
  gap: 20px;
  font-size: 12px;
  color: var(--text3, #9ab2c7);
  flex-wrap: wrap;
}

/* ====== 空状态 ====== */
.empty-state {
  text-align: center;
  padding: 60px 0;
  color: var(--text3, #9ab2c7);
}

.empty-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

.empty-state p {
  font-size: 14px;
}

/* ====== 分页 ====== */
.pagination-wrapper {
  margin-top: 20px;
  display: flex;
  justify-content: flex-end;
}
</style>
