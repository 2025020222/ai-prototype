<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import { getCategoryList, createCategory, updateCategory, toggleCategoryShow, updateCategorySort, checkCategoryDeletable, deleteCategory } from '@/api/category'
import type { AdminCategory, CategoryFormData, CheckDeletableResult } from '@/types/category'
import { defaultCategoryForm } from '@/types/category'

// ========== 列表状态 ==========
const categories = ref<AdminCategory[]>([])
const listLoading = ref(false)

// ========== 弹窗状态 ==========
const dialogVisible = ref(false)
const dialogTitle = ref('添加分类')
const isEdit = ref(false)
const formRef = ref<FormInstance>()
const formLoading = ref(false)
const formData = reactive<CategoryFormData>(defaultCategoryForm())

// ========== 排序行内编辑 ==========
const editingSortId = ref<number | null>(null)
const editingSortValue = ref(0)

// ========== 表单校验规则 ==========
const formRules: FormRules = {
  name: [{ required: true, message: '分类名称不能为空', trigger: 'blur' }],
  isShow: [{ required: true, message: '请选择是否显示', trigger: 'change' }],
}

// ========== 数据加载 ==========
async function fetchList() {
  listLoading.value = true
  try {
    const res = await getCategoryList()
    categories.value = res.data || []
    updateCounts()
  } catch {
    // request interceptor handles toast
  } finally {
    listLoading.value = false
  }
}

onMounted(() => fetchList())

// ========== 新增 ==========
function openAddDialog() {
  isEdit.value = false
  dialogTitle.value = '添加分类'
  Object.assign(formData, defaultCategoryForm())
  formRef.value?.resetFields()
  dialogVisible.value = true
}

// ========== 编辑 ==========
function openEditDialog(row: AdminCategory) {
  isEdit.value = true
  dialogTitle.value = '编辑分类'
  formData.id = row.id
  formData.name = row.name
  formData.icon = row.icon
  formData.description = row.description
  formData.sortOrder = row.sortOrder
  formData.isShow = row.isShow
  dialogVisible.value = true
}

// ========== 提交表单 ==========
async function submitForm() {
  if (!formRef.value) return
  await formRef.value.validate(async (valid) => {
    if (!valid) return

    formLoading.value = true
    try {
      if (isEdit.value && formData.id) {
        await updateCategory({ id: formData.id, ...formData })
        ElMessage.success('分类修改成功')
      } else {
        await createCategory(formData)
        ElMessage.success('分类添加成功')
      }
      dialogVisible.value = false
      await fetchList()
    } finally {
      formLoading.value = false
    }
  })
}

// ========== 显示开关 ==========
async function onToggleShow(row: AdminCategory, val: string | number | boolean) {
  const isShow = val ? 1 : 0
  try {
    await toggleCategoryShow(row.id, isShow)
    row.isShow = isShow
    ElMessage.success(isShow === 1 ? '分类已显示' : '分类已隐藏')
  } catch {
    // 失败时回滚
    row.isShow = row.isShow === 1 ? 0 : 1
  }
}

// ========== 排序行内编辑 ==========
function startEditSort(row: AdminCategory) {
  editingSortId.value = row.id
  editingSortValue.value = row.sortOrder
}

async function saveSort(row: AdminCategory) {
  if (editingSortValue.value === row.sortOrder) {
    editingSortId.value = null
    return
  }
  try {
    await updateCategorySort(row.id, editingSortValue.value)
    row.sortOrder = editingSortValue.value
    editingSortId.value = null
  } catch {
    // request interceptor handles toast
  }
}

function cancelEditSort() {
  editingSortId.value = null
}

// ========== 删除 ==========
async function onDelete(row: AdminCategory) {
  if (row.productCount > 0) {
    ElMessage.warning(`该分类下存在 ${row.productCount} 个商品，请先移除或转移商品分类`)
    return
  }

  try {
    // 二次确认：调接口检查
    const checkRes = await checkCategoryDeletable(row.id)
    const check = checkRes.data as CheckDeletableResult
    if (!check.deletable) {
      ElMessage.warning(check.reason)
      return
    }

    await ElMessageBox.confirm(
      `确定要删除分类「${row.name}」吗？删除后不可恢复。`,
      '删除确认',
      { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
    )

    await deleteCategory(row.id)
    ElMessage.success('分类已删除')
    await fetchList()
  } catch (err: unknown) {
    if (err !== 'cancel' && (err as Error)?.message !== 'cancel') {
      // toast already handled by interceptor
    }
  }
}

// ========== 表格合计行 ==========
const visibleCount = ref(0)
const hiddenCount = ref(0)
function updateCounts() {
  visibleCount.value = categories.value.filter(c => c.isShow === 1).length
  hiddenCount.value = categories.value.filter(c => c.isShow === 0).length
}
</script>

<template>
  <div class="category-page">
    <!-- 顶部操作区 -->
    <div class="page-header">
      <div class="header-left">
        <h3 class="page-title">📂 分类管理</h3>
        <span class="header-tip">
          共 {{ categories.length }} 个分类，显示 {{ visibleCount }} / 隐藏 {{ hiddenCount }}
        </span>
      </div>
      <button class="btn btn-primary" @click="openAddDialog">
        + 添加分类
      </button>
    </div>

    <!-- 分类表格 -->
    <div class="card">
      <table class="cat-table">
        <thead>
          <tr>
            <th style="width: 80px">排序</th>
            <th style="width: 200px">分类名称</th>
            <th style="width: 100px">图标</th>
            <th>描述</th>
            <th style="width: 100px">商品数</th>
            <th style="width: 100px">显示</th>
            <th style="width: 160px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="categories.length === 0 && !listLoading">
            <td colspan="7" class="empty-cell">暂无分类数据</td>
          </tr>
          <tr
            v-for="row in categories"
            :key="row.id"
            :class="{ 'row-hidden': row.isShow === 0 }"
          >
            <!-- 排序 -->
            <td class="cell-sort">
              <template v-if="editingSortId === row.id">
                <input
                  v-model.number="editingSortValue"
                  class="sort-input"
                  type="number"
                  min="0"
                  @blur="saveSort(row)"
                  @keyup.enter="($event.target as HTMLInputElement).blur()"
                  @keyup.escape="cancelEditSort"
                  autofocus
                />
              </template>
              <template v-else>
                <span
                  class="sort-badge"
                  :title="'点击编辑排序'"
                  @click="startEditSort(row)"
                >{{ row.sortOrder }}</span>
              </template>
            </td>

            <!-- 名称 -->
            <td class="cell-name">{{ row.name }}</td>

            <!-- 图标 -->
            <td class="cell-icon">
              <span class="icon-display">{{ row.icon || '📁' }}</span>
            </td>

            <!-- 描述 -->
            <td class="cell-desc">
              <span class="desc-text">{{ row.description || '-' }}</span>
            </td>

            <!-- 商品数 -->
            <td class="cell-count">
              <span :class="['count-badge', row.productCount > 0 ? 'has-products' : '']">
                {{ row.productCount }}
              </span>
            </td>

            <!-- 显示开关 -->
            <td class="cell-switch">
              <el-switch
                :model-value="row.isShow === 1"
                size="small"
                @change="(val: string | number | boolean) => onToggleShow(row, val)"
              />
            </td>

            <!-- 操作 -->
            <td class="cell-actions">
              <button class="btn btn-text" @click="openEditDialog(row)">修改</button>
              <button class="btn btn-text danger" @click="onDelete(row)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>

      <div v-if="listLoading" class="loading-row">
        <span class="spinner"></span>
        加载中...
      </div>
    </div>

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="520px"
      :close-on-click-modal="false"
      destroy-on-close
      center
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="80px"
        label-position="left"
        size="default"
      >
        <el-form-item label="分类名称" prop="name">
          <el-input v-model="formData.name" placeholder="如：水果生鲜" maxlength="32" show-word-limit />
        </el-form-item>

        <el-form-item label="分类图标" prop="icon">
          <el-input v-model="formData.icon" placeholder="如：🍎 或图片URL" />
          <div class="form-hint">可输入 emoji 表情或图片链接地址</div>
        </el-form-item>

        <el-form-item label="分类描述" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="3"
            placeholder="简要描述该分类的特点"
            maxlength="255"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="排序值" prop="sortOrder">
          <el-input-number v-model="formData.sortOrder" :min="0" :max="999" controls-position="right" />
          <div class="form-hint">数字越小越靠前</div>
        </el-form-item>

        <el-form-item label="是否显示" prop="isShow">
          <el-switch
            :model-value="formData.isShow === 1"
            size="default"
            active-text="显示"
            inactive-text="隐藏"
            @change="(val: string | number | boolean) => { formData.isShow = val ? 1 : 0 }"
          />
          <div class="form-hint">关闭后C端将不再展示该分类</div>
        </el-form-item>
      </el-form>

      <template #footer>
        <button class="btn btn-default" @click="dialogVisible = false" :disabled="formLoading">取消</button>
        <button class="btn btn-primary" @click="submitForm" :disabled="formLoading">
          <span v-if="formLoading" class="spinner"></span>
          {{ formLoading ? '保存中...' : '确定' }}
        </button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
/* ========== Page Header ========== */
.page-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
}

.header-left {
  display: flex;
  align-items: center;
  gap: 14px;
}

.page-title {
  font-size: 18px;
  font-weight: 700;
  color: var(--text);
  margin: 0;
}

.header-tip {
  font-size: 12px;
  color: var(--text3);
  padding: 3px 10px;
  background: var(--primary-light);
  border-radius: 12px;
}

/* ========== Card ========== */
.card {
  background: var(--white);
  border-radius: var(--radius);
  box-shadow: var(--shadow);
  overflow: hidden;
}

/* ========== Table ========== */
.cat-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}

.cat-table thead {
  background: #f7fafc;
}

.cat-table th {
  padding: 12px 16px;
  text-align: left;
  color: var(--text2);
  font-weight: 600;
  font-size: 12px;
  border-bottom: 1px solid var(--border);
}

.cat-table td {
  padding: 10px 16px;
  border-bottom: 1px solid var(--border);
  vertical-align: middle;
}

.cat-table tbody tr:hover {
  background: #f9fbfd;
}

.cat-table tbody tr.row-hidden {
  opacity: 0.5;
}

.empty-cell {
  text-align: center !important;
  padding: 48px 0 !important;
  color: var(--text3);
  font-size: 14px;
}

/* ========== Cell Styles ========== */
.cell-sort {
  text-align: center;
}

.sort-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  width: 32px;
  height: 24px;
  border-radius: 4px;
  background: #f0f5f8;
  color: var(--text2);
  font-size: 13px;
  cursor: pointer;
  transition: all 0.15s;
}

.sort-badge:hover {
  background: var(--primary-light);
  color: var(--primary);
}

.sort-input {
  width: 52px;
  padding: 4px 8px;
  border: 1.5px solid var(--primary);
  border-radius: 4px;
  font-size: 13px;
  text-align: center;
  outline: none;
}

.cell-name {
  font-weight: 500;
  color: var(--text);
}

.cell-icon .icon-display {
  font-size: 20px;
}

.cell-desc .desc-text {
  color: var(--text2);
  font-size: 12px;
  display: block;
  max-width: 260px;
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.cell-count {
  text-align: center;
}

.count-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 28px;
  height: 22px;
  border-radius: 11px;
  background: #f0f5f8;
  color: var(--text3);
  font-size: 12px;
}

.count-badge.has-products {
  background: #fff3e0;
  color: #e6a23c;
  font-weight: 600;
}

.cell-switch {
  text-align: center;
}

.cell-actions {
  display: flex;
  gap: 12px;
  justify-content: center;
}

/* ========== Buttons ========== */
.btn {
  display: inline-flex;
  align-items: center;
  gap: 6px;
  padding: 8px 18px;
  border: none;
  border-radius: 6px;
  font-size: 13px;
  font-weight: 600;
  cursor: pointer;
  transition: all 0.15s;
  font-family: inherit;
}

.btn-primary {
  background: var(--primary);
  color: #fff;
}

.btn-primary:hover {
  background: #267a49;
}

.btn-primary:disabled {
  opacity: 0.6;
  cursor: not-allowed;
}

.btn-default {
  background: #f0f5f8;
  color: var(--text2);
}

.btn-default:hover {
  background: #e4ecf3;
}

.btn-text {
  background: none;
  color: var(--primary);
  padding: 4px 0;
  font-weight: 500;
}

.btn-text:hover {
  opacity: 0.8;
}

.btn-text.danger {
  color: var(--danger);
}

/* ========== Form Hint ========== */
.form-hint {
  font-size: 11px;
  color: var(--text3);
  margin-top: 4px;
  line-height: 1.4;
}

/* ========== Loading ========== */
.loading-row {
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  padding: 24px;
  color: var(--text3);
  font-size: 13px;
}

.spinner {
  display: inline-block;
  width: 16px;
  height: 16px;
  border: 2px solid var(--border);
  border-top-color: var(--primary);
  border-radius: 50%;
  animation: spin 0.6s linear infinite;
}

@keyframes spin {
  to { transform: rotate(360deg); }
}
</style>

<style>
/* ========== Dialog Override (unscoped) ========== */
.el-dialog {
  border-radius: 12px !important;
}

.el-dialog__header {
  padding: 20px 24px 12px;
  border-bottom: 1px solid var(--border);
}

.el-dialog__title {
  font-size: 16px;
  font-weight: 700;
}

.el-dialog__body {
  padding: 20px 24px;
}

.el-dialog__footer {
  padding: 12px 24px 20px;
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}
</style>
