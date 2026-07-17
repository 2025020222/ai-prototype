<script setup lang="ts">
import { ref, watch } from 'vue'
import { ElMessage } from 'element-plus'
import { LOGISTICS_COMPANIES } from '@/types/order'

const props = defineProps<{ visible: boolean }>()
const emit = defineEmits<{
  (e: 'update:visible', v: boolean): void
  (e: 'confirm', data: { logisticsCompany: string; logisticsNo: string }): void
}>()

const logisticsCompany = ref('')
const logisticsNo = ref('')
const submitting = ref(false)
const noError = ref(false)

watch(() => props.visible, (val) => {
  if (val) {
    logisticsCompany.value = ''
    logisticsNo.value = ''
    noError.value = false
    submitting.value = false
  }
})

function handleConfirm() {
  if (!logisticsNo.value.trim()) {
    noError.value = true
    return
  }
  noError.value = false
  submitting.value = true
  emit('confirm', {
    logisticsCompany: logisticsCompany.value || '其他',
    logisticsNo: logisticsNo.value.trim(),
  })
}

function handleCancel() {
  emit('update:visible', false)
}
</script>

<template>
  <el-dialog
    :model-value="visible"
    title="标记发货"
    width="440px"
    :close-on-click-modal="false"
    @update:model-value="emit('update:visible', $event)"
  >
    <div class="ship-form">
      <div class="form-item">
        <label>物流公司</label>
        <el-select v-model="logisticsCompany" placeholder="请选择物流公司" style="width:100%">
          <el-option
            v-for="c in LOGISTICS_COMPANIES"
            :key="c"
            :label="c"
            :value="c"
          />
        </el-select>
      </div>
      <div class="form-item">
        <label>物流单号 <span class="required">*</span></label>
        <input
          v-model="logisticsNo"
          type="text"
          class="form-input"
          :class="{ 'has-error': noError }"
          placeholder="请输入物流单号"
          maxlength="64"
        />
        <span v-if="noError" class="error-msg">请输入物流单号</span>
      </div>
    </div>

    <template #footer>
      <el-button @click="handleCancel">取消</el-button>
      <el-button type="primary" :loading="submitting" @click="handleConfirm">确认发货</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.ship-form {
  padding: 8px 0;
}

.form-item {
  margin-bottom: 18px;
}

.form-item label {
  display: block;
  font-size: 13px;
  font-weight: 500;
  color: var(--text, #1d2b3a);
  margin-bottom: 6px;
}

.required {
  color: var(--danger, #e84545);
}

.form-input {
  width: 100%;
  height: 38px;
  padding: 0 12px;
  border: 1px solid var(--border, #e4ecf3);
  border-radius: 6px;
  font-size: 13px;
  outline: none;
  transition: border-color 0.2s;
  box-sizing: border-box;
}

.form-input:focus {
  border-color: var(--primary, #2e8b57);
}

.form-input.has-error {
  border-color: var(--danger, #e84545);
}

.error-msg {
  display: block;
  font-size: 12px;
  color: var(--danger, #e84545);
  margin-top: 4px;
}
</style>
