<script setup lang="ts">
import { ref, watch } from 'vue'

const props = defineProps<{ visible: boolean }>()
const emit = defineEmits<{
  (e: 'update:visible', v: boolean): void
  (e: 'confirm', reason: string): void
}>()

const reason = ref('')
const submitting = ref(false)
const reasonError = ref(false)

watch(() => props.visible, (val) => {
  if (val) {
    reason.value = ''
    reasonError.value = false
    submitting.value = false
  }
})

function handleConfirm() {
  if (!reason.value.trim()) {
    reasonError.value = true
    return
  }
  reasonError.value = false
  submitting.value = true
  emit('confirm', reason.value.trim())
}

function handleCancel() {
  emit('update:visible', false)
}
</script>

<template>
  <el-dialog
    :model-value="visible"
    title="驳回退款"
    width="460px"
    :close-on-click-modal="false"
    @update:model-value="emit('update:visible', $event)"
  >
    <div class="reject-form">
      <div class="form-item">
        <label>驳回原因 <span class="required">*</span></label>
        <textarea
          v-model="reason"
          class="form-textarea"
          :class="{ 'has-error': reasonError }"
          placeholder="请填写驳回退款的原因，用户端可见"
          rows="4"
          maxlength="255"
        ></textarea>
        <span v-if="reasonError" class="error-msg">请填写驳回原因</span>
        <span class="char-count">{{ reason.length }}/255</span>
      </div>
    </div>

    <template #footer>
      <el-button @click="handleCancel">取消</el-button>
      <el-button type="danger" :loading="submitting" @click="handleConfirm">确认驳回</el-button>
    </template>
  </el-dialog>
</template>

<style scoped>
.reject-form {
  padding: 8px 0;
}

.form-item {
  position: relative;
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

.form-textarea {
  width: 100%;
  padding: 10px 12px;
  border: 1px solid var(--border, #e4ecf3);
  border-radius: 6px;
  font-size: 13px;
  resize: vertical;
  outline: none;
  transition: border-color 0.2s;
  box-sizing: border-box;
  font-family: inherit;
}

.form-textarea:focus {
  border-color: var(--primary, #2e8b57);
}

.form-textarea.has-error {
  border-color: var(--danger, #e84545);
}

.error-msg {
  display: block;
  font-size: 12px;
  color: var(--danger, #e84545);
  margin-top: 4px;
}

.char-count {
  position: absolute;
  right: 4px;
  bottom: 4px;
  font-size: 11px;
  color: var(--text3, #9ab2c7);
}
</style>
