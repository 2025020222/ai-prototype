import request from './request'
import type { ApiResponse } from './product'
import type { AdminCategory, CategoryFormData, CheckDeletableResult } from '@/types/category'

/** 分类列表（全量） */
export function getCategoryList(): Promise<ApiResponse<AdminCategory[]>> {
  return request.get('/admin/category/list')
}

/** 新增分类 */
export function createCategory(data: CategoryFormData): Promise<ApiResponse<AdminCategory>> {
  return request.post('/admin/category/create', data)
}

/** 编辑分类 */
export function updateCategory(data: CategoryFormData & { id: number }): Promise<ApiResponse<AdminCategory>> {
  return request.put('/admin/category/update', data)
}

/** 切换显示/隐藏 */
export function toggleCategoryShow(categoryId: number, isShow: number): Promise<ApiResponse<null>> {
  return request.put('/admin/category/toggle-show', null, { params: { categoryId, isShow } })
}

/** 更新排序 */
export function updateCategorySort(categoryId: number, sortOrder: number): Promise<ApiResponse<null>> {
  return request.put('/admin/category/sort', null, { params: { categoryId, sortOrder } })
}

/** 检查可删除性 */
export function checkCategoryDeletable(categoryId: number): Promise<ApiResponse<CheckDeletableResult>> {
  return request.get('/admin/category/check-deletable', { params: { categoryId } })
}

/** 删除分类 */
export function deleteCategory(categoryId: number): Promise<ApiResponse<null>> {
  return request.post('/admin/category/delete', null, { params: { categoryId } })
}
