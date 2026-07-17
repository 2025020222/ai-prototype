<template>
  <div class="tab-bar">
    <div
      v-for="tab in tabs"
      :key="tab.key"
      class="tab-item"
      :class="{ active: modelValue === tab.key }"
      @click="switchTab(tab.key)"
    >
      <span class="tab-icon">{{ tab.icon }}</span>
      {{ tab.label }}
    </div>
  </div>
</template>

<script setup lang="ts">
defineProps<{
  modelValue: string
}>()

const emit = defineEmits<{
  (e: 'update:modelValue', val: string): void
}>()

const tabs = [
  { key: 'home', icon: '🏠', label: '首页' },
  { key: 'hot', icon: '🔥', label: '热榜' },
  { key: 'mine', icon: '👤', label: '我的' },
]

function switchTab(key: string) {
  emit('update:modelValue', key)
}
</script>

<style scoped>
.tab-bar {
  height: 56px;
  background: var(--white);
  display: flex;
  align-items: center;
  border-top: 1px solid var(--border);
  flex-shrink: 0;
  z-index: 100;
}
.tab-item {
  flex: 1;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  cursor: pointer;
  color: var(--text-muted, #8f9caa);
  font-size: 10px;
  gap: 3px;
  transition: var(--transition);
}
.tab-icon {
  font-size: 22px;
  line-height: 1;
}
.tab-item.active {
  color: var(--primary, #4a90d9);
  font-weight: 600;
}
</style>
