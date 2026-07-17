/**
 * B端-分类管理 类型定义
 */

/** 分类（B端管理视图） */
export interface AdminCategory {
  id: number
  name: string
  icon: string
  description: string
  sortOrder: number
  isShow: number
  productCount: number
  createTime: string
  updateTime: string
}

/** 分类表单数据 */
export interface CategoryFormData {
  id?: number
  name: string
  icon: string
  description: string
  sortOrder: number
  isShow: number
}

/** 可删除性检查结果 */
export interface CheckDeletableResult {
  deletable: boolean
  reason: string
  productCount: number
}

/** 表单初始值 */
export function defaultCategoryForm(): CategoryFormData {
  return {
    name: '',
    icon: '',
    description: '',
    sortOrder: 0,
    isShow: 0,
  }
}
