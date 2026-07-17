<template>
  <div class="page-hot">
    <!-- NavBar -->
    <van-nav-bar title="热榜" />

    <!-- Hot List -->
    <div class="main-content">
      <div v-if="loading" class="empty-state">
        <van-loading size="24" color="#4A90D9" />
        <p style="margin-top: 8px;">加载中...</p>
      </div>
      <div v-else-if="products.length === 0" class="empty-state">
        <div class="empty-icon">🏆</div>
        <p>暂无热榜数据</p>
      </div>
      <div v-else class="hot-list">
        <div
          v-for="(item, index) in products"
          :key="item.id"
          class="hot-item"
          @click="goDetail(item.id)"
        >
          <!-- Rank -->
          <div class="hot-rank" :class="rankClass(index)">
            <template v-if="index === 0">🥇</template>
            <template v-else-if="index === 1">🥈</template>
            <template v-else-if="index === 2">🥉</template>
            <template v-else>{{ index + 1 }}</template>
          </div>
          <!-- Image -->
          <img
            class="hot-img"
            :src="item.mainImage"
            :alt="item.name"
            loading="lazy"
            @error="onImgError"
          />
          <!-- Info -->
          <div class="hot-info">
            <div class="title">{{ item.name }}</div>
            <div class="price">¥{{ item.price.toFixed(2) }}</div>
            <div class="sales">已售 {{ item.sales }}</div>
          </div>
          <!-- Buy Button -->
          <button v-if="item.stock > 0" class="hot-buy" @click.stop="goDetail(item.id)">
            去购买
          </button>
          <span v-else class="hot-buy sold-out">已抢光</span>
        </div>

        <!-- Load more -->
        <div
          v-if="hasMore"
          class="load-more"
          @click="loadMore"
        >
          <span v-if="loadingMore">加载中...</span>
          <span v-else>加载更多</span>
        </div>
        <div v-else-if="products.length > 0" class="no-more">
          —— 已经到底了 ——
        </div>
      </div>
    </div>

    <!-- Error -->
    <div v-if="error" class="error-toast" @click="fetchData">{{ error }}</div>

    <!-- TabBar -->
    <TabBar v-model="activeTab" @update:model-value="onTabChange" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, computed } from 'vue'
import { useRouter } from 'vue-router'
import { productApi } from '../api/product'
import type { ProductItem } from '../types/product'
import TabBar from '../components/TabBar.vue'

const router = useRouter()
const activeTab = ref('hot')
const loading = ref(true)
const loadingMore = ref(false)
const error = ref('')

const products = ref<ProductItem[]>([])
const page = ref(1)
const total = ref(0)
const pageSize = 20

const hasMore = computed(() => products.value.length < total.value)

function rankClass(index: number) {
  if (index === 0) return 'gold'
  if (index === 1) return 'silver'
  if (index === 2) return 'bronze'
  return ''
}

function goDetail(id: number) {
  router.push('/detail/' + id)
}

function onTabChange(val: string) {
  if (val === 'hot') return
  if (val === 'home') {
    router.push('/')
  } else if (val === 'mine') {
    router.push('/profile')
  }
}

function onImgError(e: Event) {
  const img = e.target as HTMLImageElement
  if (img.dataset.retried) return
  img.dataset.retried = '1'
  img.src =
    'data:image/svg+xml,' +
    encodeURIComponent(
      '<svg xmlns="http://www.w3.org/2000/svg" width="70" height="70">' +
        '<rect fill="#f0f0f0" width="70" height="70" rx="10"/>' +
        '<text x="35" y="40" text-anchor="middle" fill="#999" font-size="12">图片</text></svg>'
    )
}

async function fetchData() {
  loading.value = true
  error.value = ''
  try {
    const res = await productApi.getHotProducts(page.value, pageSize)
    products.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (e: any) {
    error.value = '网络异常，请下拉刷新重试'
    console.error(e)
  } finally {
    loading.value = false
  }
}

async function loadMore() {
  if (loadingMore.value) return
  loadingMore.value = true
  try {
    page.value++
    const res = await productApi.getHotProducts(page.value, pageSize)
    products.value = products.value.concat(res.data.records || [])
    total.value = res.data.total || 0
  } catch (e: any) {
    page.value--
    console.error(e)
  } finally {
    loadingMore.value = false
  }
}

onMounted(() => {
  fetchData()
})
</script>

<style scoped>
.page-hot {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: var(--primary-bg, #f5f8fd);
}

.main-content {
  flex: 1;
  overflow-y: auto;
}

/* Hot List */
.hot-list {
  padding: 12px 12px 24px;
}
.hot-item {
  display: flex;
  align-items: center;
  gap: 12px;
  background: var(--white);
  padding: 12px;
  border-radius: var(--radius-sm, 10px);
  margin-bottom: 8px;
  box-shadow: var(--shadow-sm);
  cursor: pointer;
  transition: var(--transition);
}
.hot-item:hover {
  box-shadow: var(--shadow-md);
}

/* Rank */
.hot-rank {
  width: 36px;
  text-align: center;
  font-size: 18px;
  font-weight: 700;
  flex-shrink: 0;
  color: var(--text-muted, #8f9caa);
}
.hot-rank.gold {
  font-size: 24px;
}
.hot-rank.silver {
  font-size: 24px;
}
.hot-rank.bronze {
  font-size: 24px;
}

/* Image */
.hot-img {
  width: 70px;
  height: 70px;
  border-radius: 10px;
  object-fit: cover;
  flex-shrink: 0;
}

/* Info */
.hot-info {
  flex: 1;
  min-width: 0;
}
.hot-info .title {
  font-size: 14px;
  font-weight: 600;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
  margin-bottom: 4px;
}
.hot-info .price {
  font-size: 18px;
  font-weight: 700;
  color: var(--price, #e84b3c);
}
.hot-info .sales {
  font-size: 11px;
  color: var(--text-muted, #8f9caa);
  margin-top: 2px;
}

/* Buy Button */
.hot-buy {
  padding: 6px 16px;
  background: var(--primary, #4a90d9);
  color: #fff;
  border: none;
  border-radius: 16px;
  font-size: 13px;
  cursor: pointer;
  flex-shrink: 0;
  transition: var(--transition);
}
.hot-buy:hover {
  background: var(--primary-dark, #357abd);
}
.hot-buy.sold-out {
  background: #ccc;
  cursor: not-allowed;
  color: #fff;
}

/* Load more */
.load-more {
  text-align: center;
  padding: 16px;
  color: var(--primary, #4a90d9);
  font-size: 13px;
  cursor: pointer;
}
.no-more {
  text-align: center;
  padding: 16px;
  color: var(--text-muted, #8f9caa);
  font-size: 12px;
}

/* Empty */
.empty-state {
  text-align: center;
  padding: 80px 20px;
  color: var(--text-muted, #8f9caa);
}
.empty-icon {
  font-size: 48px;
  margin-bottom: 12px;
}

/* Error */
.error-toast {
  margin: 8px 12px;
  padding: 10px 16px;
  background: #fff3f0;
  color: var(--price, #e84b3c);
  border-radius: 8px;
  font-size: 13px;
  text-align: center;
  cursor: pointer;
}
</style>
