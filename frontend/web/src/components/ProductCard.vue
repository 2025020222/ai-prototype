<template>
  <div
    class="product-card"
    :class="{ 'sold-out': item.stock <= 0 }"
    @click="handleClick"
  >
    <div class="img-wrap">
      <img
        :src="item.mainImage"
        :alt="item.name"
        loading="lazy"
        @error="onImgError"
      />
      <span v-if="item.stock <= 0" class="sold-out-badge">已售罄</span>
    </div>
    <div class="info">
      <div class="title">{{ item.name }}</div>
      <div class="bottom">
        <div class="price">
          <span class="unit">¥</span>{{ formatPrice(item.price) }}
        </div>
        <button v-if="item.stock > 0" class="btn buy" @click.stop="handleBuy">
          去购买
        </button>
        <span v-else class="btn sold-out-btn">已抢光</span>
      </div>
    </div>
  </div>
</template>

<script setup lang="ts">
import type { ProductItem } from '../types/product'

const props = defineProps<{
  item: ProductItem
}>()

const emit = defineEmits<{
  (e: 'click', id: number): void
}>()

function handleClick() {
  if (props.item.stock > 0) {
    emit('click', props.item.id)
  }
}

function handleBuy() {
  emit('click', props.item.id)
}

function formatPrice(price: number) {
  return price.toFixed(2)
}

function onImgError(e: Event) {
  const img = e.target as HTMLImageElement
  if (img.dataset.retried) return
  img.dataset.retried = '1'
  // Fallback SVG placeholder
  img.src =
    'data:image/svg+xml,' +
    encodeURIComponent(
      '<svg xmlns="http://www.w3.org/2000/svg" width="360" height="180">' +
        '<rect fill="#f0f0f0" width="360" height="180" rx="8"/>' +
        '<text x="180" y="96" text-anchor="middle" fill="#999" font-size="14">图片加载失败</text>' +
        '</svg>'
    )
}
</script>

<style scoped>
.product-card {
  background: var(--white);
  border-radius: var(--radius-md, 14px);
  margin-bottom: 10px;
  overflow: hidden;
  box-shadow: var(--shadow-sm);
  cursor: pointer;
  transition: var(--transition);
  position: relative;
}
.product-card:hover {
  box-shadow: var(--shadow-md);
}
.sold-out {
  cursor: default;
  opacity: 0.85;
}
.img-wrap {
  position: relative;
  width: 100%;
  height: 180px;
  overflow: hidden;
}
.img-wrap img {
  width: 100%;
  height: 100%;
  object-fit: cover;
}
.sold-out-badge {
  position: absolute;
  top: 8px;
  right: 8px;
  background: rgba(0, 0, 0, 0.65);
  color: #fff;
  font-size: 11px;
  padding: 3px 8px;
  border-radius: 4px;
}
.info {
  padding: 10px 12px 12px;
}
.title {
  font-size: 14px;
  font-weight: 600;
  color: var(--text);
  display: -webkit-box;
  -webkit-line-clamp: 2;
  -webkit-box-orient: vertical;
  overflow: hidden;
  line-height: 1.4;
  margin-bottom: 8px;
}
.bottom {
  display: flex;
  align-items: center;
  justify-content: space-between;
}
.price {
  font-size: 20px;
  font-weight: 700;
  color: var(--price, #e84b3c);
}
.unit {
  font-size: 13px;
}
.btn {
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: var(--transition);
  border: none;
  outline: none;
}
.btn.buy {
  background: var(--primary, #4a90d9);
  color: #fff;
}
.btn.buy:hover {
  background: var(--primary-dark, #357abd);
}
.sold-out-btn {
  padding: 6px 16px;
  border-radius: 20px;
  font-size: 13px;
  font-weight: 600;
  background: #ccc;
  color: #fff;
  cursor: not-allowed;
  display: inline-block;
}
</style>
