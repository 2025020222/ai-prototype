import request from './request'
import type { AdminProduct, CategoryOption, CheckDeletableResult } from '@/types/product'

export interface PageData<T> {
  records: T[]
  total: number
  current: number
  size: number
  pages: number
}

export interface ApiResponse<T> {
  code: number
  message: string
  data: T
  count: number | null
}

/** 获取分类选项（下拉用） */
export function getCategoryOptions(): Promise<ApiResponse<CategoryOption[]>> {
  return request.get('/admin/product/category-options')
}

/** 商品列表 */
export function getProductList(params: {
  keyword?: string
  categoryId?: number
  page?: number
  size?: number
}): Promise<ApiResponse<PageData<AdminProduct>>> {
  return request.get('/admin/product/list', { params })
}

/** 新增商品 */
export function createProduct(data: Record<string, any>): Promise<ApiResponse<AdminProduct>> {
  return request.post('/admin/product/create', data)
}

/** 编辑商品 */
export function updateProduct(data: Record<string, any>): Promise<ApiResponse<AdminProduct>> {
  return request.put('/admin/product/update', data)
}

/** 上下架切换 */
export function toggleProduct(productId: number, status: number): Promise<ApiResponse<null>> {
  return request.put('/admin/product/toggle', null, { params: { productId, status } })
}

/** 更新排序值 */
export function updateSort(productId: number, sortOrder: number): Promise<ApiResponse<null>> {
  return request.put('/admin/product/sort', null, { params: { productId, sortOrder } })
}

/** 更新虚拟销量 */
export function updateVirtualSales(productId: number, virtualSales: number): Promise<ApiResponse<null>> {
  return request.put('/admin/product/virtual-sales', null, { params: { productId, virtualSales } })
}

/** 检查是否可删除 */
export function checkDeletable(productId: number): Promise<ApiResponse<CheckDeletableResult>> {
  return request.get('/admin/product/check-deletable', { params: { productId } })
}

/** 删除商品 */
export function deleteProduct(productId: number): Promise<ApiResponse<null>> {
  return request.post('/admin/product/delete', null, { params: { productId } })
}
