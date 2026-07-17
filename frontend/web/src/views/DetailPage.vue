<template>
  <div class="page-detail">
    <!-- NavBar -->
    <div class="nav-bar">
      <span class="back-btn" @click="goBack">←</span>
      <span class="title">商品详情</span>
    </div>

    <!-- Content -->
    <div v-if="loading" class="loading-state">
      <van-loading size="24" color="#4A90D9" />
      <p>加载中...</p>
    </div>

    <div v-else-if="detailError" class="empty-state">
      <div class="empty-icon">📦</div>
      <p>{{ detailError }}</p>
      <button class="retry-btn" @click="fetchDetail">重新加载</button>
    </div>

    <template v-else-if="product">
      <div class="main-content">
        <!-- Image Carousel -->
        <div class="detail-img-wrap">
          <img
            :key="'img-' + activeImgIndex"
            :src="currentImage"
            :alt="product.name"
            @error="onImgError"
          />
          <span
            v-if="imageList.length > 1"
            class="img-arrow prev"
            @click="prevImage"
          >❮</span>
          <span
            v-if="imageList.length > 1"
            class="img-arrow next"
            @click="nextImage"
          >❯</span>
          <span class="detail-page-num">{{ activeImgIndex + 1 }}/{{ imageList.length }}</span>
        </div>

        <!-- Price & Info -->
        <div class="detail-info">
          <div class="detail-price">¥{{ product.price.toFixed(2) }}</div>
          <div class="detail-title">{{ product.name }}</div>
          <div class="detail-desc">{{ product.description }}</div>
        </div>

        <!-- Service Bar -->
        <div class="service-bar" @click="showServiceModal = true">
          <div class="svc"><span class="svc-icon">🛡️</span>正品保证</div>
          <div class="svc"><span class="svc-icon">🍎</span>坏果包赔</div>
          <div class="svc"><span class="svc-icon">🔄</span>24h退换</div>
          <span class="arrow">›</span>
        </div>

        <!-- Detail Blocks -->
        <div class="detail-blocks">
          <!-- Main Image Block -->
          <div class="detail-block">
            <img
              :src="product.mainImage"
              alt=""
              @error="(e: any) => { e.target.style.display = 'none' }"
            />
            <div class="tag-row">
              <span class="tag">{{ product.description }}</span>
              <span v-if="product.categoryName" class="tag">{{ product.categoryName }}</span>
            </div>
            <div class="text">
              {{ product.description }}，产地直发，新鲜到家。精选优质{{ product.name.split(' ')[0] }}，每一颗都经过严格筛选，确保品质上乘。
            </div>
          </div>

          <!-- Purchase Notes -->
          <div class="detail-block">
            <div class="notes-card">
              <div class="notes-title">📦 购买须知</div>
              <div class="text">
                • 下单后48小时内发货<br />
                • 生鲜产品不支持7天无理由退货<br />
                • 坏果包赔，收货后24小时内联系客服<br />
                • 已售 {{ product.sales }} 件
              </div>
            </div>
          </div>
        </div>

        <div style="height: 70px;"></div>
      </div>

      <!-- Bottom Bar -->
      <div class="bottom-bar">
        <div class="bar-icons">
          <div class="bar-icon" @click="$router.push('/')">
            <span class="icon">🏠</span>首页
          </div>
          <div class="bar-icon" @click="toggleFavorite">
            <span class="icon" :class="{ favorited: product.isFavorited }">
              {{ product.isFavorited ? '★' : '☆' }}
            </span>收藏
          </div>
        </div>
        <button
          v-if="product.stock > 0"
          class="buy-btn"
          @click="goSettle"
        >单独购买</button>
        <button
          v-else
          class="buy-btn sold-out"
          disabled
        >已抢光</button>
      </div>
    </template>

    <!-- Service Modal -->
    <van-overlay :show="showServiceModal" @click="showServiceModal = false">
      <div class="service-modal" @click.stop>
        <div class="modal-header">
          <h3>服务说明</h3>
          <button class="modal-close" @click="showServiceModal = false">✕</button>
        </div>
        <div class="modal-body">
          <div class="svc-detail">
            <span class="svc-detail-icon">🛡️</span>
            <div>
              <div class="svc-detail-title">正品保证</div>
              <div class="svc-detail-desc">所有水果生鲜均为原产地直采，保证新鲜正品</div>
            </div>
          </div>
          <div class="svc-detail">
            <span class="svc-detail-icon">🍎</span>
            <div>
              <div class="svc-detail-title">坏果包赔</div>
              <div class="svc-detail-desc">收到商品后发现坏果，24小时内联系客服，坏多少赔多少</div>
            </div>
          </div>
          <div class="svc-detail">
            <span class="svc-detail-icon">🔄</span>
            <div>
              <div class="svc-detail-title">24小时退换</div>
              <div class="svc-detail-desc">收货后24小时内可申请退换货，方便又安心</div>
            </div>
          </div>
        </div>
      </div>
    </van-overlay>
  </div>
</template>

<script setup lang="ts">
import { ref, computed, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { showToast, showSuccessToast } from 'vant'
import { productApi } from '../api/product'
import { authState } from '../stores/auth'
import type { ProductDetail } from '../types/product'

const route = useRoute()
const router = useRouter()

const loading = ref(true)
const detailError = ref('')
const product = ref<ProductDetail | null>(null)
const activeImgIndex = ref(0)
const showServiceModal = ref(false)

const imageList = computed(() => {
  if (!product.value) return []
  if (product.value.images && product.value.images.trim()) {
    return product.value.images.split('|').filter(Boolean)
  }
  return [product.value.mainImage]
})

const currentImage = computed(() => {
  return imageList.value[activeImgIndex.value] || ''
})

function prevImage() {
  activeImgIndex.value = (activeImgIndex.value - 1 + imageList.value.length) % imageList.value.length
}

function nextImage() {
  activeImgIndex.value = (activeImgIndex.value + 1) % imageList.value.length
}

function onImgError(e: Event) {
  const img = e.target as HTMLImageElement
  if (img.dataset.retried) return
  img.dataset.retried = '1'
  img.src =
    'data:image/svg+xml,' +
    encodeURIComponent(
      '<svg xmlns="http://www.w3.org/2000/svg" width="360" height="280">' +
        '<rect fill="#f0f0f0" width="360" height="280" rx="8"/>' +
        '<text x="180" y="146" text-anchor="middle" fill="#999" font-size="14">图片加载失败</text></svg>'
    )
}

function goBack() {
  router.back()
}

function goSettle() {
  if (!authState.isLoggedIn) {
    showToast('请先登录')
    router.push('/login')
    return
  }
  const id = route.params.id
  router.push('/settle/' + id)
}

async function toggleFavorite() {
  if (!authState.isLoggedIn) {
    showToast('请先登录')
    router.push('/login')
    return
  }
  if (!product.value) return

  try {
    if (product.value.isFavorited) {
      await productApi.removeFavorite(product.value.id)
      product.value.isFavorited = false
      showSuccessToast('已取消收藏')
    } else {
      await productApi.addFavorite(product.value.id)
      product.value.isFavorited = true
      showSuccessToast('已加入收藏')
    }
  } catch (e: any) {
    showToast(e.message || '操作失败')
  }
}

async function fetchDetail() {
  loading.value = true
  detailError.value = ''
  activeImgIndex.value = 0
  try {
    const id = Number(route.params.id)
    if (!id || isNaN(id)) {
      detailError.value = '商品不存在'
      return
    }
    const res = await productApi.getProductDetail(id)
    if (!res.data) {
      detailError.value = '商品不存在'
      return
    }
    if (res.data.status === 0) {
      detailError.value = '该商品已下架'
      return
    }
    product.value = res.data
  } catch (e: any) {
    detailError.value = e.message || '网络异常，请稍后重试'
  } finally {
    loading.value = false
  }
}

onMounted(() => {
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
.nav-bar .title {
  color: #fff;
  font-size: 17px;
  font-weight: 700;
  letter-spacing: 0.5px;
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
  transition: var(--transition);
}
.nav-bar .back-btn:hover {
  background: rgba(255, 255, 255, 0.15);
}

/* Content */
.main-content {
  flex: 1;
  overflow-y: auto;
}

/* Image Carousel */
.detail-img-wrap {
  position: relative;
  width: 100%;
  height: 280px;
  overflow: hidden;
  background: #f0f0f0;
}
.detail-img-wrap img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.img-arrow {
  position: absolute;
  top: 50%;
  transform: translateY(-50%);
  width: 28px;
  height: 28px;
  background: rgba(0, 0, 0, 0.3);
  color: #fff;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  font-size: 14px;
  transition: var(--transition);
  user-select: none;
}
.img-arrow:hover {
  background: rgba(0, 0, 0, 0.5);
}
.img-arrow.prev {
  left: 8px;
}
.img-arrow.next {
  right: 8px;
}
.detail-page-num {
  position: absolute;
  bottom: 10px;
  right: 12px;
  background: rgba(0, 0, 0, 0.5);
  color: #fff;
  font-size: 11px;
  padding: 3px 8px;
  border-radius: 10px;
}

/* Detail Info */
.detail-info {
  padding: 16px;
  background: var(--white);
}
.detail-price {
  font-size: 28px;
  font-weight: 700;
  color: var(--price, #e84b3c);
}
.detail-title {
  font-size: 16px;
  font-weight: 700;
  margin: 8px 0 4px;
  color: var(--text, #1a2233);
}
.detail-desc {
  font-size: 13px;
  color: var(--text-secondary, #5a6a80);
}

/* Service Bar */
.service-bar {
  display: flex;
  gap: 20px;
  padding: 12px 16px;
  background: var(--white);
  border-top: 1px solid var(--border, #dce7f5);
  cursor: pointer;
  align-items: center;
}
.service-bar .svc {
  display: flex;
  align-items: center;
  gap: 4px;
  font-size: 12px;
  color: var(--text-secondary, #5a6a80);
}
.service-bar .svc-icon {
  color: var(--primary, #4a90d9);
  font-size: 14px;
}
.service-bar .arrow {
  margin-left: auto;
  color: var(--text-muted, #8f9caa);
  font-size: 16px;
}

/* Detail Blocks */
.detail-blocks {
  padding: 12px;
}
.detail-block {
  margin-bottom: 12px;
}
.detail-block img {
  width: 100%;
  border-radius: var(--radius-md, 14px);
}
.tag-row {
  display: flex;
  gap: 6px;
  margin: 8px 0;
}
.tag {
  background: var(--primary-light, #ebf2fd);
  color: var(--primary-dark, #357abd);
  padding: 3px 10px;
  border-radius: 12px;
  font-size: 11px;
  font-weight: 600;
}
.text {
  font-size: 13px;
  color: var(--text-secondary, #5a6a80);
  line-height: 1.7;
}

/* Purchase Notes Card */
.notes-card {
  background: var(--primary-light, #ebf2fd);
  padding: 16px;
  border-radius: var(--radius-md, 14px);
}
.notes-title {
  font-weight: 700;
  margin-bottom: 8px;
  font-size: 14px;
}

/* Bottom Bar */
.bottom-bar {
  position: sticky;
  bottom: 0;
  background: var(--white);
  display: flex;
  align-items: center;
  padding: 8px 16px;
  padding-bottom: max(8px, env(safe-area-inset-bottom));
  border-top: 1px solid var(--border, #dce7f5);
  box-shadow: 0 -2px 10px rgba(0, 0, 0, 0.05);
  z-index: 50;
}
.bar-icons {
  display: flex;
  gap: 16px;
  margin-right: 16px;
}
.bar-icon {
  display: flex;
  flex-direction: column;
  align-items: center;
  font-size: 10px;
  color: var(--text-secondary, #5a6a80);
  cursor: pointer;
  gap: 2px;
}
.bar-icon .icon {
  font-size: 22px;
}
.bar-icon .icon.favorited {
  color: #f0a030;
}
.buy-btn {
  flex: 1;
  padding: 14px;
  border: none;
  border-radius: 24px;
  font-size: 15px;
  font-weight: 700;
  cursor: pointer;
  color: #fff;
  background: var(--price, #e84b3c);
  text-align: center;
}
.buy-btn.sold-out {
  background: #ccc;
  cursor: not-allowed;
}

/* Loading / Empty */
.loading-state {
  text-align: center;
  padding: 100px 20px;
  color: var(--text-muted, #8f9caa);
}
.loading-state p {
  margin-top: 8px;
}
.empty-state {
  text-align: center;
  padding: 100px 20px;
  color: var(--text-muted, #8f9caa);
}
.empty-icon {
  font-size: 48px;
  margin-bottom: 12px;
}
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

/* Service Modal */
.service-modal {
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
.modal-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 16px;
  border-bottom: 1px solid var(--border, #dce7f5);
}
.modal-header h3 {
  font-size: 16px;
  font-weight: 700;
}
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
.modal-body {
  padding: 16px;
}
.svc-detail {
  display: flex;
  gap: 10px;
  margin-bottom: 14px;
  align-items: flex-start;
}
.svc-detail:last-child {
  margin-bottom: 0;
}
.svc-detail-icon {
  font-size: 24px;
}
.svc-detail-title {
  font-weight: 600;
  font-size: 14px;
}
.svc-detail-desc {
  font-size: 12px;
  color: var(--text-secondary, #5a6a80);
  margin-top: 2px;
}
</style>
