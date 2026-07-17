<template>
  <div class="page-home">
    <!-- Banner Carousel -->
    <div v-if="banners.length > 0" class="banner-wrap">
      <div class="banner-track" :style="{ transform: `translateX(-${bannerIndex * 100}%)` }">
        <div v-for="(b, i) in banners" :key="b.id" class="banner-slide">
          <img :src="b.imageUrl" alt="banner" @error="onBannerImgError($event, i)" />
        </div>
      </div>
      <span
        v-if="banners.length > 1"
        class="banner-arrow prev"
        @click="prevBanner"
      >❮</span>
      <span
        v-if="banners.length > 1"
        class="banner-arrow next"
        @click="nextBanner"
      >❯</span>
      <div v-if="banners.length > 1" class="banner-dots">
        <span
          v-for="(_, i) in banners"
          :key="i"
          class="banner-dot"
          :class="{ active: i === bannerIndex }"
          @click="goBanner(i)"
        ></span>
      </div>
    </div>

    <!-- Category Grid -->
    <div class="cat-grid">
      <div
        v-for="cat in categories"
        :key="cat.id"
        class="cat-item"
        @click="goCategory(cat.id)"
      >
        <div class="cat-icon" :style="{ background: catBg(cat.name) }">
          {{ cat.icon }}
        </div>
        <div class="cat-name">{{ cat.name }}</div>
      </div>
    </div>

    <!-- Product List -->
    <div class="product-list">
      <ProductCard
        v-for="p in products"
        :key="p.id"
        :item="p"
        @click="goDetail"
      />
    </div>

    <!-- Brand Slogan -->
    <div class="brand-slogan">🍃 邻鲜优选 · 新鲜每一天</div>
    <div style="height: 12px;"></div>

    <!-- Loading / Empty -->
    <div v-if="loading" class="empty-state">
      <van-loading size="24" color="#4A90D9" />
      <p style="margin-top: 8px;">加载中...</p>
    </div>
    <div v-if="!loading && products.length === 0" class="empty-state">
      <div class="empty-icon">📦</div>
      <p>暂无商品，敬请期待</p>
    </div>

    <!-- Error toast -->
    <div v-if="error" class="error-toast" @click="fetchData">{{ error }}</div>

    <!-- TabBar -->
    <TabBar v-model="activeTab" @update:model-value="onTabChange" />
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'
import { useRouter } from 'vue-router'
import { productApi } from '../api/product'
import type { BannerItem, CategoryItem, ProductItem } from '../types/product'
import ProductCard from '../components/ProductCard.vue'
import TabBar from '../components/TabBar.vue'

const router = useRouter()
const activeTab = ref('home')
const loading = ref(true)
const error = ref('')

const banners = ref<BannerItem[]>([])
const categories = ref<CategoryItem[]>([])
const products = ref<ProductItem[]>([])

const bannerIndex = ref(0)
let bannerTimer: ReturnType<typeof setInterval> | null = null

function startBanner() {
  if (banners.value.length <= 1) return
  bannerTimer = setInterval(() => {
    bannerIndex.value = (bannerIndex.value + 1) % banners.value.length
  }, 3000)
}

function stopBanner() {
  if (bannerTimer) {
    clearInterval(bannerTimer)
    bannerTimer = null
  }
}

function prevBanner() {
  bannerIndex.value =
    (bannerIndex.value - 1 + banners.value.length) % banners.value.length
  resetBannerTimer()
}

function nextBanner() {
  bannerIndex.value = (bannerIndex.value + 1) % banners.value.length
  resetBannerTimer()
}

function goBanner(i: number) {
  bannerIndex.value = i
  resetBannerTimer()
}

function resetBannerTimer() {
  stopBanner()
  startBanner()
}

function catBg(name: string) {
  const map: Record<string, string> = {
    水果生鲜: '#FFF0E8',
    食品粮油: '#FFF8E8',
    特卖促销: '#FFE8E8',
    进口水果: '#E8F0FF',
  }
  return map[name] || '#F0F4FA'
}

function goCategory(catId: number) {
  router.push({ path: '/category', query: { catId } })
}

function goDetail(id: number) {
  router.push('/detail/' + id)
}

function onTabChange(val: string) {
  activeTab.value = val
  if (val === 'home') return
  if (val === 'hot') {
    router.push('/hot')
  } else if (val === 'mine') {
    router.push('/profile')
  }
}

function onBannerImgError(e: Event, _i: number) {
  const img = e.target as HTMLImageElement
  if (img.dataset.retried) return
  img.dataset.retried = '1'
  img.src =
    'data:image/svg+xml,' +
    encodeURIComponent(
      '<svg xmlns="http://www.w3.org/2000/svg" width="360" height="160">' +
        '<rect fill="#f0f4fa" width="360" height="160" rx="8"/>' +
        '<text x="180" y="86" text-anchor="middle" fill="#999" font-size="14">Banner</text></svg>'
    )
}

async function fetchData() {
  loading.value = true
  error.value = ''
  try {
    const res = await productApi.getHomeData()
    banners.value = res.data.banners || []
    categories.value = res.data.categories || []
    products.value = res.data.products || []
    if (banners.value.length > 1) startBanner()
  } catch (e: any) {
    error.value = '网络异常，请下拉刷新重试'
    console.error(e)
  } finally {
    loading.value = false
  }
}

onMounted(() => {
  fetchData()
})

onUnmounted(() => {
  stopBanner()
})
</script>

<style scoped>
.page-home {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: var(--primary-bg, #f5f8fd);
}

/* Banner */
.banner-wrap {
  position: relative;
  margin: 12px 12px 0;
  border-radius: var(--radius-md, 14px);
  overflow: hidden;
  height: 160px;
}
.banner-track {
  display: flex;
  transition: transform 0.4s ease;
  height: 100%;
}
.banner-slide {
  flex: 0 0 100%;
  height: 100%;
}
.banner-slide img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.banner-arrow {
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
.banner-arrow:hover {
  background: rgba(0, 0, 0, 0.5);
}
.banner-arrow.prev {
  left: 8px;
}
.banner-arrow.next {
  right: 8px;
}
.banner-dots {
  position: absolute;
  bottom: 10px;
  left: 50%;
  transform: translateX(-50%);
  display: flex;
  gap: 6px;
}
.banner-dot {
  width: 6px;
  height: 6px;
  border-radius: 50%;
  background: rgba(255, 255, 255, 0.5);
  cursor: pointer;
  transition: var(--transition);
}
.banner-dot.active {
  background: var(--white);
  width: 18px;
  border-radius: 3px;
}

/* Category Grid */
.cat-grid {
  display: grid;
  grid-template-columns: repeat(4, 1fr);
  gap: 8px;
  padding: 12px;
}
.cat-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 6px;
  background: var(--white);
  padding: 12px 6px;
  border-radius: var(--radius-sm, 10px);
  cursor: pointer;
  transition: var(--transition);
  box-shadow: var(--shadow-sm);
}
.cat-item:hover {
  transform: translateY(-2px);
  box-shadow: var(--shadow-md);
}
.cat-icon {
  width: 40px;
  height: 40px;
  border-radius: 12px;
  display: flex;
  align-items: center;
  justify-content: center;
  font-size: 22px;
}
.cat-name {
  font-size: 11px;
  color: var(--text-secondary, #5a6a80);
  font-weight: 500;
}

/* Product List */
.product-list {
  padding: 0 12px 12px;
  flex: 1;
}

/* Brand */
.brand-slogan {
  text-align: center;
  padding: 16px;
  font-size: 12px;
  color: var(--text-muted, #8f9caa);
  background: var(--white);
  margin: 0 12px;
  border-radius: var(--radius-sm, 10px);
}

/* Empty */
.empty-state {
  text-align: center;
  padding: 60px 20px;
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
