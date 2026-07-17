<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { showToast } from 'vant'
import { productApi } from '../api/product'
import type { FavoriteItem } from '../types/product'
import { authState } from '../stores/auth'

const router = useRouter()

const loading = ref(true)
const favorites = ref<FavoriteItem[]>([])
const removingId = ref<number | null>(null)

async function loadFavorites() {
  loading.value = true
  try {
    const res = await productApi.getFavoriteList()
    favorites.value = res.data || []
  } catch {
    // 错误已在拦截器中 toast
  } finally {
    loading.value = false
  }
}

async function removeFavorite(item: FavoriteItem) {
  removingId.value = item.productId
  try {
    await productApi.removeFavorite(item.productId)
    favorites.value = favorites.value.filter(f => f.favoriteId !== item.favoriteId)
    showToast('已取消收藏')
  } catch {
    // 错误已在拦截器中 toast
  } finally {
    removingId.value = null
  }
}

function goDetail(id: number) {
  router.push('/detail/' + id)
}

function onImgError(e: Event) {
  const img = e.target as HTMLImageElement
  img.src = 'data:image/svg+xml,' + encodeURIComponent(
    '<svg xmlns="http://www.w3.org/2000/svg" width="80" height="80">' +
    '<rect fill="#f0f4fa" width="80" height="80" rx="10"/>' +
    '<text x="40" y="45" text-anchor="middle" fill="#999" font-size="12">暂无图片</text></svg>'
  )
}

function getStockLabel(stock: number, status: number): string {
  if (status === 0) return '已下架'
  if (stock <= 0) return '已售罄'
  return ''
}

onMounted(() => {
  if (!authState.isLoggedIn) {
    router.replace('/login')
    return
  }
  loadFavorites()
})
</script>

<template>
  <div class="favorites-page">
    <van-nav-bar
      title="我的收藏"
      left-arrow
      @click-left="router.back()"
    />

    <!-- Loading -->
    <div v-if="loading" class="loading-wrap">
      <van-loading size="36" vertical>加载中...</van-loading>
    </div>

    <!-- Empty State -->
    <template v-else-if="favorites.length === 0">
      <div class="empty-state">
        <div class="empty-icon">⭐</div>
        <p>暂无收藏商品，去逛逛吧</p>
        <van-button
          round
          type="primary"
          style="margin-top: 16px;"
          @click="router.push('/')"
        >
          去逛逛
        </van-button>
      </div>
    </template>

    <!-- Favorite List -->
    <template v-else>
      <div class="fav-list">
        <div
          v-for="item in favorites"
          :key="item.favoriteId"
          class="fav-card"
        >
          <img
            :src="item.productImg"
            :alt="item.productName"
            class="fav-img"
            @error="onImgError"
          />
          <div class="fav-info">
            <div class="fav-name">
              {{ item.productName }}
              <span v-if="getStockLabel(item.productStock, item.productStatus)" class="stock-tag">
                {{ getStockLabel(item.productStock, item.productStatus) }}
              </span>
            </div>
            <div class="fav-price">
              <span class="unit">¥</span>{{ (item.productPrice || 0).toFixed(2) }}
            </div>
          </div>
          <button
            class="fav-buy"
            :disabled="item.productStock <= 0 || item.productStatus === 0"
            @click="goDetail(item.productId)"
          >
            {{ item.productStatus === 0 ? '已下架' : (item.productStock <= 0 ? '已抢光' : '去购买') }}
          </button>
          <span
            class="fav-star"
            :class="{ removing: removingId === item.productId }"
            @click="removeFavorite(item)"
          >
            ★
          </span>
        </div>
      </div>
    </template>
  </div>
</template>

<style scoped>
.favorites-page {
  min-height: 100vh;
  background: #F5F8FD;
  padding-bottom: 20px;
}

.loading-wrap {
  display: flex;
  justify-content: center;
  padding-top: 80px;
}

/* Empty State */
.empty-state {
  text-align: center;
  padding: 100px 20px;
  color: #8F9CAA;
}
.empty-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

/* Favorite List */
.fav-list {
  padding: 8px 12px;
}

.fav-card {
  display: flex;
  align-items: center;
  gap: 12px;
  background: #fff;
  margin-bottom: 8px;
  padding: 12px;
  border-radius: 12px;
  box-shadow: 0 2px 10px rgba(74, 144, 217, 0.06);
  transition: box-shadow 0.25s;
}
.fav-card:hover {
  box-shadow: 0 6px 20px rgba(74, 144, 217, 0.12);
}

.fav-img {
  width: 80px;
  height: 80px;
  border-radius: 10px;
  object-fit: cover;
  flex-shrink: 0;
  background: #f5f5f5;
}

.fav-info {
  flex: 1;
  min-width: 0;
}

.fav-name {
  font-size: 14px;
  font-weight: 600;
  color: #1A2233;
  line-height: 1.4;
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  margin-bottom: 6px;
}

.stock-tag {
  display: inline-block;
  font-size: 10px;
  font-weight: 500;
  color: #E84B3C;
  background: #FFF0F0;
  padding: 1px 6px;
  border-radius: 4px;
  margin-left: 4px;
  vertical-align: middle;
}

.fav-price {
  font-size: 18px;
  font-weight: 700;
  color: #E84B3C;
}
.fav-price .unit {
  font-size: 13px;
}

.fav-buy {
  flex-shrink: 0;
  padding: 7px 16px;
  background: linear-gradient(135deg, #5BA0F5, #4A90D9);
  color: #fff;
  border: none;
  border-radius: 16px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: opacity 0.25s;
}
.fav-buy:hover {
  opacity: 0.85;
}
.fav-buy:disabled {
  background: #ccc;
  cursor: not-allowed;
}

.fav-star {
  flex-shrink: 0;
  font-size: 24px;
  color: #F0A030;
  cursor: pointer;
  padding: 4px;
  transition: transform 0.2s, opacity 0.2s;
  user-select: none;
}
.fav-star:hover {
  transform: scale(1.15);
}
.fav-star.removing {
  opacity: 0.4;
  pointer-events: none;
}
</style>
