<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue'
import { ElMessage, ElMessageBox, type FormInstance, type FormRules } from 'element-plus'
import {
  getCategoryOptions,
  getProductList,
  createProduct,
  updateProduct,
  toggleProduct,
  updateSort,
  updateVirtualSales,
  checkDeletable,
  deleteProduct,
} from '@/api/product'
import { UNIT_OPTIONS } from '@/types/product'
import type { AdminProduct, CategoryOption, ProductFormData } from '@/types/product'

// ==================== 列表 ====================
const loading = ref(false)
const tableData = ref<AdminProduct[]>([])
const total = ref(0)
const currentPage = ref(1)
const pageSize = ref(20)

// ==================== 筛选 ====================
const keyword = ref('')
const selectedCategoryId = ref<number | undefined>(undefined)
const categoryOptions = ref<CategoryOption[]>([])

// ==================== 弹窗 ====================
const dialogVisible = ref(false)
const dialogTitle = ref('添加商品')
const isEditing = ref(false)
const formRef = ref<FormInstance>()
const submitting = ref(false)

const formData = reactive<ProductFormData>(getEmptyForm())

function getEmptyForm(): ProductFormData {
  return {
    productId: undefined,
    name: '',
    categoryId: null,
    description: '',
    price: null,
    stock: null,
    warning: 10,
    weight: 0,
    unit: 'kg',
    virtualSales: 0,
    sortOrder: 0,
    status: 1,
    mainImage: '',
    images: '',
    detail: '',
    subDetail: '',
    remark: '',
  }
}

const formRules: FormRules = {
  name: [{ required: true, message: '商品名称不能为空', trigger: 'blur' }],
  categoryId: [{ required: true, message: '请选择商品分类', trigger: 'change' }],
  price: [
    { required: true, message: '价格不能为空', trigger: 'blur' },
    { type: 'number', min: 0.01, message: '价格需为大于0的数字', trigger: 'blur' },
  ],
  stock: [
    { required: true, message: '库存不能为空', trigger: 'blur' },
    { type: 'integer', min: 0, message: '库存不能为负数', trigger: 'blur' },
  ],
  mainImage: [{ required: true, message: '商品主图不能为空', trigger: 'blur' }],
}

// ==================== 行内编辑 ====================
const editingSortId = ref<number | null>(null)
const editingSortVal = ref(0)
const editingVsId = ref<number | null>(null)
const editingVsVal = ref(0)

// ==================== 库存合计 ====================
const warningCount = ref(0)
const zeroStockCount = ref(0)

function updateCounts() {
  warningCount.value = tableData.value.filter(
    (p) => p.warning > 0 && p.stock <= p.warning && p.stock > 0
  ).length
  zeroStockCount.value = tableData.value.filter((p) => p.stock === 0).length
}

// ==================== 生命周期 ====================
onMounted(() => {
  fetchCategories()
  fetchList()
})

async function fetchCategories() {
  try {
    const res = await getCategoryOptions()
    categoryOptions.value = res.data || []
  } catch {
    // 分类下拉加载失败不阻塞主流程
  }
}

async function fetchList() {
  loading.value = true
  try {
    const res = await getProductList({
      keyword: keyword.value || undefined,
      categoryId: selectedCategoryId.value,
      page: currentPage.value,
      size: pageSize.value,
    })
    tableData.value = res.data.records || []
    total.value = res.data.total || 0
    updateCounts()
  } catch {
    // 拦截器统一处理
  } finally {
    loading.value = false
  }
}

// ==================== 筛选 ====================
function handleSearch() {
  currentPage.value = 1
  fetchList()
}

function handleReset() {
  keyword.value = ''
  selectedCategoryId.value = undefined
  currentPage.value = 1
  fetchList()
}

function handlePageChange(page: number) {
  currentPage.value = page
  fetchList()
}

function handleSizeChange(size: number) {
  pageSize.value = size
  currentPage.value = 1
  fetchList()
}

// ==================== 上下架 ====================
async function handleToggle(row: AdminProduct) {
  const newStatus = row.status === 1 ? 0 : 1
  try {
    await toggleProduct(row.id, newStatus)
    row.status = newStatus
    ElMessage.success(newStatus === 1 ? '已上架' : '已下架')
  } catch {
    // 拦截器统一处理
  }
}

// ==================== 排序行内编辑 ====================
function startEditSort(row: AdminProduct) {
  editingSortId.value = row.id
  editingSortVal.value = row.sortOrder
}

async function saveSort(row: AdminProduct) {
  if (editingSortVal.value === row.sortOrder) {
    editingSortId.value = null
    return
  }
  try {
    await updateSort(row.id, editingSortVal.value)
    row.sortOrder = editingSortVal.value
    ElMessage.success('排序已更新')
  } catch {
    // 拦截器统一处理
  } finally {
    editingSortId.value = null
  }
}

function cancelEditSort() {
  editingSortId.value = null
}

// ==================== 虚拟销量行内编辑 ====================
function startEditVs(row: AdminProduct) {
  editingVsId.value = row.id
  editingVsVal.value = row.virtualSales
}

async function saveVs(row: AdminProduct) {
  if (editingVsVal.value === row.virtualSales) {
    editingVsId.value = null
    return
  }
  try {
    await updateVirtualSales(row.id, editingVsVal.value)
    row.virtualSales = editingVsVal.value
    ElMessage.success('虚拟销量已更新')
  } catch {
    // 拦截器统一处理
  } finally {
    editingVsId.value = null
  }
}

function cancelEditVs() {
  editingVsId.value = null
}

// ==================== 新增/编辑弹窗 ====================
function openCreateDialog() {
  isEditing.value = false
  dialogTitle.value = '添加商品'
  Object.assign(formData, getEmptyForm())
  formRef.value?.resetFields()
  dialogVisible.value = true
}

function openEditDialog(row: AdminProduct) {
  isEditing.value = true
  dialogTitle.value = '修改商品'
  formData.productId = row.id
  formData.name = row.name
  formData.categoryId = row.categoryId
  formData.description = row.description || ''
  formData.price = row.price
  formData.stock = row.stock
  formData.warning = row.warning ?? 10
  formData.weight = row.weight ?? 0
  formData.unit = row.unit || 'kg'
  formData.virtualSales = row.virtualSales ?? 0
  formData.sortOrder = row.sortOrder ?? 0
  formData.status = row.status
  formData.mainImage = row.mainImage || ''
  formData.images = row.images || ''
  formData.detail = row.detail || ''
  formData.subDetail = row.subDetail || ''
  formData.remark = row.remark || ''
  dialogVisible.value = true
}

async function handleSubmit() {
  if (!formRef.value) return
  try {
    await formRef.value.validate()
  } catch {
    return
  }

  submitting.value = true
  try {
    if (isEditing.value) {
      await updateProduct({ ...formData })
      ElMessage.success('修改成功')
    } else {
      await createProduct({ ...formData })
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    await fetchList()
  } catch {
    // 拦截器统一处理
  } finally {
    submitting.value = false
  }
}

// ==================== 删除 ====================
async function handleDelete(row: AdminProduct) {
  try {
    const checkRes = await checkDeletable(row.id)
    if (!checkRes.data.deletable) {
      ElMessage.warning(checkRes.data.reason || '该商品存在未完成订单，无法删除')
      return
    }
  } catch {
    return
  }

  try {
    await ElMessageBox.confirm(
      `确定要删除商品「${row.name}」吗？删除后不可恢复。`,
      '删除确认',
      { confirmButtonText: '确定删除', cancelButtonText: '取消', type: 'warning' }
    )
  } catch {
    return
  }

  try {
    await deleteProduct(row.id)
    ElMessage.success('已删除')
    await fetchList()
  } catch {
    // 拦截器统一处理
  }
}

// ==================== 工具 ====================
function getStockClass(row: AdminProduct): string {
  if (row.warning > 0 && row.stock <= row.warning && row.stock > 0) return 'stock-warning'
  if (row.stock === 0) return 'stock-zero'
  return ''
}

function getStockLabel(row: AdminProduct): string {
  if (row.stock === 0) return '售罄'
  if (row.warning > 0 && row.stock <= row.warning) return '低库存'
  return ''
}

function getImageFallback(e: Event) {
  (e.target as HTMLImageElement).style.display = 'none'
}
</script>

<template>
  <div class="product-page">
    <!-- 顶部标题区 -->
    <div class="page-header">
      <div class="header-left">
        <h3 class="page-title">📦 商品管理</h3>
        <span class="header-tip">
          共 {{ total }} 件商品
          <template v-if="warningCount > 0">，<span class="tip-warn">⚠ 低库存 {{ warningCount }}</span></template>
          <template v-if="zeroStockCount > 0">，<span class="tip-zero">售罄 {{ zeroStockCount }}</span></template>
        </span>
      </div>
      <button class="btn btn-primary" @click="openCreateDialog">
        + 添加商品
      </button>
    </div>

    <!-- 筛选栏 -->
    <div class="filter-bar">
      <div class="filter-item">
        <input
          v-model="keyword"
          class="filter-input"
          placeholder="商品名称关键词"
          @keyup.enter="handleSearch"
        />
      </div>
      <div class="filter-item">
        <select v-model="selectedCategoryId" class="filter-select" @change="handleSearch">
          <option :value="undefined">全部分类</option>
          <option v-for="c in categoryOptions" :key="c.id" :value="c.id">{{ c.name }}</option>
        </select>
      </div>
      <button class="btn btn-search" @click="handleSearch">搜索</button>
      <button class="btn btn-reset" @click="handleReset">重置</button>
    </div>

    <!-- 表格 -->
    <div class="card">
      <table class="product-table">
        <thead>
          <tr>
            <th style="width: 64px">ID</th>
            <th style="min-width: 200px">商品名称</th>
            <th style="width: 100px">价格</th>
            <th style="width: 80px">上架</th>
            <th style="width: 80px">排序</th>
            <th style="width: 90px">虚拟销量</th>
            <th style="width: 100px">库存</th>
            <th style="width: 140px">操作</th>
          </tr>
        </thead>
        <tbody>
          <tr v-if="tableData.length === 0 && !loading">
            <td colspan="8" class="empty-cell">
              {{ keyword || selectedCategoryId ? '未找到匹配的商品，请调整筛选条件' : '暂无商品，点击「添加商品」开始' }}
            </td>
          </tr>
          <tr
            v-for="row in tableData"
            :key="row.id"
            :class="{ 'row-off': row.status === 0 }"
          >
            <!-- ID -->
            <td class="cell-id">{{ row.id }}</td>

            <!-- 商品名称 -->
            <td class="cell-name">
              <div class="product-cell">
                <div class="product-img-wrap">
                  <img
                    v-if="row.mainImage"
                    :src="row.mainImage"
                    class="product-thumb"
                    @error="getImageFallback"
                  />
                  <span v-else class="product-thumb-fallback">{{ row.name.charAt(0) }}</span>
                </div>
                <div class="product-info">
                  <span class="product-name">{{ row.name }}</span>
                  <span class="product-cat">{{ row.categoryName }}</span>
                </div>
              </div>
            </td>

            <!-- 价格 -->
            <td class="cell-price">¥{{ row.price }}</td>

            <!-- 上架开关 -->
            <td class="cell-switch">
              <el-switch
                :model-value="row.status === 1"
                size="small"
                @change="() => handleToggle(row)"
              />
            </td>

            <!-- 排序 -->
            <td class="cell-sort">
              <template v-if="editingSortId === row.id">
                <input
                  v-model.number="editingSortVal"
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
                  title="点击编辑排序"
                  @click="startEditSort(row)"
                >{{ row.sortOrder }}</span>
              </template>
            </td>

            <!-- 虚拟销量 -->
            <td class="cell-sort">
              <template v-if="editingVsId === row.id">
                <input
                  v-model.number="editingVsVal"
                  class="sort-input"
                  type="number"
                  min="0"
                  @blur="saveVs(row)"
                  @keyup.enter="($event.target as HTMLInputElement).blur()"
                  @keyup.escape="cancelEditVs"
                  autofocus
                />
              </template>
              <template v-else>
                <span
                  class="sort-badge"
                  title="点击编辑虚拟销量"
                  @click="startEditVs(row)"
                >{{ row.virtualSales }}</span>
              </template>
            </td>

            <!-- 库存 -->
            <td class="cell-stock">
              <span :class="getStockClass(row)">{{ row.stock }}</span>
              <span v-if="getStockLabel(row)" :class="['stock-tag', getStockClass(row)]">
                {{ getStockLabel(row) }}
              </span>
            </td>

            <!-- 操作 -->
            <td class="cell-actions">
              <button class="btn btn-text" @click="openEditDialog(row)">修改</button>
              <button class="btn btn-text danger" @click="handleDelete(row)">删除</button>
            </td>
          </tr>
        </tbody>
      </table>

      <div v-if="loading" class="loading-row">
        <span class="spinner"></span>
        加载中...
      </div>
    </div>

    <!-- 分页 -->
    <el-pagination
      v-if="total > 0"
      v-model:current-page="currentPage"
      v-model:page-size="pageSize"
      :total="total"
      :page-sizes="[10, 20, 50, 100]"
      layout="total, sizes, prev, pager, next, jumper"
      background
      @current-change="handlePageChange"
      @size-change="handleSizeChange"
    />

    <!-- 新增/编辑弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="dialogTitle"
      width="640px"
      :close-on-click-modal="false"
      destroy-on-close
      center
    >
      <el-form
        ref="formRef"
        :model="formData"
        :rules="formRules"
        label-width="100px"
        label-position="left"
        size="default"
      >
        <el-form-item label="商品名称" prop="name">
          <el-input v-model="formData.name" placeholder="请输入商品名称" maxlength="128" show-word-limit />
        </el-form-item>

        <el-form-item label="商品分类" prop="categoryId">
          <el-select v-model="formData.categoryId" placeholder="请选择分类" style="width: 100%">
            <el-option v-for="c in categoryOptions" :key="c.id" :label="c.name" :value="c.id" />
          </el-select>
        </el-form-item>

        <el-form-item label="商品简介" prop="description">
          <el-input
            v-model="formData.description"
            type="textarea"
            :rows="2"
            placeholder="简要描述商品亮点"
            maxlength="255"
            show-word-limit
          />
        </el-form-item>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="价格" prop="price">
              <el-input v-model.number="formData.price" placeholder="0.00">
                <template #prefix>¥</template>
              </el-input>
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="库存" prop="stock">
              <el-input v-model.number="formData.stock" placeholder="0" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="8">
            <el-form-item label="重量">
              <el-input v-model.number="formData.weight" placeholder="0" />
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="单位">
              <el-select v-model="formData.unit" style="width: 100%">
                <el-option v-for="u in UNIT_OPTIONS" :key="u.value" :label="u.label" :value="u.value" />
              </el-select>
            </el-form-item>
          </el-col>
          <el-col :span="8">
            <el-form-item label="预警阈值">
              <el-input v-model.number="formData.warning" placeholder="10" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-row :gutter="16">
          <el-col :span="12">
            <el-form-item label="排序值">
              <el-input-number v-model="formData.sortOrder" :min="0" :max="999" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
          <el-col :span="12">
            <el-form-item label="虚拟销量">
              <el-input-number v-model="formData.virtualSales" :min="0" :max="999999" controls-position="right" style="width: 100%" />
            </el-form-item>
          </el-col>
        </el-row>

        <el-form-item label="商品主图" prop="mainImage">
          <el-input v-model="formData.mainImage" placeholder="请输入主图图片URL" />
          <div class="form-hint">必填，C端商品列表展示用</div>
        </el-form-item>

        <el-form-item label="商品相册" prop="images">
          <el-input
            v-model="formData.images"
            type="textarea"
            :rows="2"
            placeholder='["url1","url2"] 格式的JSON数组'
          />
        </el-form-item>

        <el-form-item label="商品详情" prop="detail">
          <el-input
            v-model="formData.detail"
            type="textarea"
            :rows="3"
            placeholder="商品详情（支持富文本HTML），C端商品详情页展示"
          />
        </el-form-item>

        <el-form-item label="详情副文本" prop="subDetail">
          <el-input
            v-model="formData.subDetail"
            type="textarea"
            :rows="2"
            placeholder="产品参数/食用方法/储存建议等，C端可见"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>

        <el-form-item label="商家备注" prop="remark">
          <el-input
            v-model="formData.remark"
            type="textarea"
            :rows="2"
            placeholder="商家内部备注，仅管理员可见"
            maxlength="500"
            show-word-limit
          />
        </el-form-item>
      </el-form>

      <template #footer>
        <button class="btn btn-default" @click="dialogVisible = false" :disabled="submitting">取消</button>
        <button class="btn btn-primary" @click="handleSubmit" :disabled="submitting">
          <span v-if="submitting" class="spinner"></span>
          {{ submitting ? '保存中...' : '确定' }}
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
  margin-bottom: 16px;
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

.tip-warn { color: var(--warning); font-weight: 600; }
.tip-zero { color: var(--danger); font-weight: 600; }

/* ========== Filter Bar ========== */
.filter-bar {
  display: flex;
  align-items: center;
  gap: 10px;
  margin-bottom: 16px;
}

.filter-item {
  position: relative;
}

.filter-input {
  padding: 8px 14px;
  border: 1px solid var(--border);
  border-radius: 6px;
  font-size: 13px;
  color: var(--text);
  background: var(--white);
  outline: none;
  width: 200px;
  transition: border-color 0.15s;
  font-family: inherit;
}

.filter-input:focus {
  border-color: var(--primary);
}

.filter-input::placeholder {
  color: var(--text3);
}

.filter-select {
  padding: 8px 32px 8px 12px;
  border: 1px solid var(--border);
  border-radius: 6px;
  font-size: 13px;
  color: var(--text);
  background: var(--white);
  outline: none;
  appearance: none;
  background-image: url("data:image/svg+xml,%3Csvg xmlns='http://www.w3.org/2000/svg' width='12' height='12' viewBox='0 0 24 24' fill='none' stroke='%239ab2c7' stroke-width='2'%3E%3Cpath d='M6 9l6 6 6-6'/%3E%3C/svg%3E");
  background-repeat: no-repeat;
  background-position: right 10px center;
  cursor: pointer;
  font-family: inherit;
  min-width: 140px;
}

.filter-select:focus {
  border-color: var(--primary);
}

/* ========== Card & Table ========== */
.card {
  background: var(--white);
  border-radius: var(--radius);
  box-shadow: var(--shadow);
  overflow: hidden;
}

.product-table {
  width: 100%;
  border-collapse: collapse;
  font-size: 13px;
}

.product-table thead {
  background: #f7fafc;
}

.product-table th {
  padding: 12px 16px;
  text-align: left;
  color: var(--text2);
  font-weight: 600;
  font-size: 12px;
  border-bottom: 1px solid var(--border);
  white-space: nowrap;
}

.product-table td {
  padding: 10px 16px;
  border-bottom: 1px solid var(--border);
  vertical-align: middle;
}

.product-table tbody tr:hover {
  background: #f9fbfd;
}

.product-table tbody tr.row-off {
  opacity: 0.45;
}

.empty-cell {
  text-align: center !important;
  padding: 48px 0 !important;
  color: var(--text3);
  font-size: 14px;
}

/* ========== Cell Styles ========== */
.cell-id {
  color: var(--text3);
  font-size: 12px;
  text-align: center;
}

.cell-name .product-cell {
  display: flex;
  align-items: center;
  gap: 10px;
}

.product-img-wrap {
  width: 36px;
  height: 36px;
  flex-shrink: 0;
  border-radius: 6px;
  overflow: hidden;
  border: 1px solid var(--border);
}

.product-thumb {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.product-thumb-fallback {
  width: 100%;
  height: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  background: var(--primary-light);
  color: var(--primary);
  font-weight: 700;
  font-size: 13px;
}

.product-info {
  display: flex;
  flex-direction: column;
  gap: 2px;
  min-width: 0;
}

.product-name {
  font-weight: 500;
  color: var(--text);
  overflow: hidden;
  text-overflow: ellipsis;
  white-space: nowrap;
}

.product-cat {
  font-size: 11px;
  color: var(--text3);
}

.cell-price {
  color: var(--danger);
  font-weight: 700;
  font-size: 14px;
  text-align: center;
}

.cell-switch {
  text-align: center;
}

.cell-sort {
  text-align: center;
}

.sort-badge {
  display: inline-flex;
  align-items: center;
  justify-content: center;
  min-width: 32px;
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
  width: 56px;
  padding: 4px 8px;
  border: 1.5px solid var(--primary);
  border-radius: 4px;
  font-size: 13px;
  text-align: center;
  outline: none;
  font-family: inherit;
}

.cell-stock {
  text-align: center;
}

.cell-stock .stock-warning {
  color: var(--warning);
  font-weight: 600;
}

.cell-stock .stock-zero {
  color: var(--text3);
}

.stock-tag {
  display: inline-block;
  font-size: 10px;
  padding: 1px 6px;
  border-radius: 4px;
  margin-left: 6px;
  font-weight: 600;
  vertical-align: middle;
}

.stock-tag.stock-warning {
  background: #fff3e0;
  color: var(--warning);
}

.stock-tag.stock-zero {
  background: #f0f0f0;
  color: var(--text3);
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
  white-space: nowrap;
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

.btn-default:disabled {
  opacity: 0.5;
  cursor: not-allowed;
}

.btn-search {
  background: var(--primary);
  color: #fff;
}

.btn-search:hover {
  background: #267a49;
}

.btn-reset {
  background: #f0f5f8;
  color: var(--text2);
}

.btn-reset:hover {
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

/* ============ Element Plus Overrides ============ */
.el-switch.is-checked .el-switch__core {
  background-color: var(--primary);
  border-color: var(--primary);
}

.el-pagination {
  margin-top: 16px;
  justify-content: flex-end;
}
</style>
