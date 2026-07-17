/** B端商品实体 */
export interface AdminProduct {
  id: number
  name: string
  price: number
  description: string
  stock: number
  warning: number
  weight: number
  unit: string
  sales: number
  virtualSales: number
  sortOrder: number
  status: number // 1上架 0下架
  mainImage: string
  images: string
  detail: string
  subDetail: string
  remark: string
  categoryId: number
  categoryName: string
  createTime: string
  updateTime: string
}

/** 分类下拉选项 */
export interface CategoryOption {
  id: number
  name: string
}

/** 可删除性检查结果 */
export interface CheckDeletableResult {
  deletable: boolean
  reason: string
}

/** 新增/编辑表单数据 */
export interface ProductFormData {
  productId?: number // 编辑时使用
  name: string
  categoryId: number | null
  description: string
  price: number | null
  stock: number | null
  warning: number
  weight: number
  unit: string
  virtualSales: number
  sortOrder: number
  status: number
  mainImage: string
  images: string
  detail: string
  subDetail: string
  remark: string
}

/** 单位下拉选项 */
export const UNIT_OPTIONS = [
  { label: 'kg', value: 'kg' },
  { label: 'g', value: 'g' },
  { label: '斤', value: '斤' },
]
