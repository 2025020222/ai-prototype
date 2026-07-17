<template>
  <div class="page-category">
    <!-- NavBar -->
    <van-nav-bar title="分类" left-arrow @click-left="goBack" />

    <!-- Category Tabs -->
    <div class="cat-tabs-wrap">
      <div class="cat-tabs" ref="tabsRef">
        <div
          class="cat-tab"
          :class="{ active: !activeCatId }"
          @click="selectCategory(null)"
        >
          全部
        </div>
        <div
          v-for="cat in categories"
          :key="cat.id"
          class="cat-tab"
          :class="{ active: activeCatId === cat.id }"
          @click="selectCategory(cat.id)"
        >
          {{ cat.name }}
        </div>
      </div>
    </div>

    <!-- Product List -->
    <div class="main-content">
      <div v-if="loading" class="empty-state">
        <van-loading size="24" color="#4A90D9" />
        <p style="margin-top: 8px;">加载中...</p>
      </div>
      <div v-else-if="products.length === 0" class="empty-state">
        <div class="empty-icon">📦</div>
        <p>{{ activeCatId ? '该分类暂无商品' : '暂无商品，敬请期待' }}</p>
      </div>
      <div v-else class="product-list">
        <ProductCard
          v-for="p in products"
          :key="p.id"
          :item="p"
          @click="goDetail"
        />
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
    <div v-if="error" class="error-toast" @click="fetchProducts">{{ error }}</div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue'
import { useRoute, useRouter } from 'vue-router'
import { productApi } from '../api/product'
import type { CategoryItem, ProductItem } from '../types/product'
import ProductCard from '../components/ProductCard.vue'

const route = useRoute()
const router = useRouter()
const loading = ref(true)
const loadingMore = ref(false)
const error = ref('')

const categories = ref<CategoryItem[]>([])
const activeCatId = ref<number | null>(null)
const products = ref<ProductItem[]>([])
const page = ref(1)
const total = ref(0)
const pageSize = 20

const hasMore = computed(() => products.value.length < total.value)

function goBack() {
  router.push('/')
}

function selectCategory(catId: number | null) {
  if (activeCatId.value === catId) return
  activeCatId.value = catId
  page.value = 1
  products.value = []
  fetchProducts()
}

function goDetail(id: number) {
  router.push('/detail/' + id)
}

async function fetchProducts() {
  loading.value = true
  error.value = ''
  try {
    const res = await productApi.getProductList(
      activeCatId.value,
      page.value,
      pageSize
    )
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
    const res = await productApi.getProductList(
      activeCatId.value,
      page.value,
      pageSize
    )
    products.value = products.value.concat(res.data.records || [])
    total.value = res.data.total || 0
  } catch (e: any) {
    page.value--
    console.error(e)
  } finally {
    loadingMore.value = false
  }
}

// Load categories for tabs (from home data or a dedicated endpoint)
async function loadCategories() {
  try {
    const res = await productApi.getHomeData()
    categories.value = res.data.categories || []
  } catch (e) {
    console.error(e)
  }
}

onMounted(() => {
  // Check if we arrived with a pre-selected category
  const catId = route.query.catId
  if (catId) {
    activeCatId.value = Number(catId)
  }
  loadCategories()
  fetchProducts()
})
</script>

<script lang="ts">
import { computed } from 'vue'
</script>

<style scoped>
.page-category {
  display: flex;
  flex-direction: column;
  min-height: 100vh;
  background: var(--primary-bg, #f5f8fd);
}

/* Category Tabs */
.cat-tabs-wrap {
  background: var(--white);
  border-bottom: 1px solid var(--border);
}
.cat-tabs {
  display: flex;
  gap: 0;
  padding: 0 12px;
  overflow-x: auto;
  white-space: nowrap;
  -webkit-overflow-scrolling: touch;
}
.cat-tabs::-webkit-scrollbar {
  height: 0;
}
.cat-tab {
  padding: 10px 16px;
  font-size: 13px;
  color: var(--text-secondary, #5a6a80);
  cursor: pointer;
  border-bottom: 2px solid transparent;
  transition: var(--transition);
  flex-shrink: 0;
  font-weight: 500;
  user-select: none;
}
.cat-tab.active {
  color: var(--primary, #4a90d9);
  border-bottom-color: var(--primary, #4a90d9);
  font-weight: 700;
}

/* Content */
.main-content {
  flex: 1;
  overflow-y: auto;
}

.product-list {
  padding: 12px 12px 24px;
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
