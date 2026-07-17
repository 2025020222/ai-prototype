/** 首页聚合数据 */
export interface HomeData {
  banners: BannerItem[]
  categories: CategoryItem[]
  products: ProductItem[]
}

export interface BannerItem {
  id: number
  imageUrl: string
  linkUrl: string
  sortOrder: number
}

export interface CategoryItem {
  id: number
  name: string
  icon: string
  sortOrder: number
}

export interface ProductItem {
  id: number
  name: string
  price: number
  description: string
  stock: number
  sales: number
  mainImage: string
  images: string | null
  categoryId: number | null
  categoryName: string
  sortOrder: number
}

export interface ProductPage {
  records: ProductItem[]
  total: number
  current: number
  size: number
}

/** 商品详情（含收藏状态） */
export interface ProductDetail {
  id: number
  name: string
  price: number
  description: string
  stock: number
  sales: number
  mainImage: string
  images: string | null
  categoryId: number | null
  categoryName: string
  sortOrder: number
  status: number
  /** 当前用户是否已收藏（未登录false） */
  isFavorited: boolean
}

/** 收藏检查结果 */
export interface FavoriteCheck {
  productId: number
  isFavorited: boolean
}

/** 收藏列表项 */
export interface FavoriteItem {
  favoriteId: number
  productId: number
  productName: string
  productPrice: number
  productImg: string
  productStock: number
  productStatus: number
  favoriteTime: string
}

// ==================== 订单相关类型 ====================

/** 订单视图（完整版） */
export interface OrderVO {
  id: number
  orderNo: string
  userId: number
  productId: number
  productName: string
  productImage: string
  quantity: number
  amount: number
  payMethod: string
  status: string          // pending | paid | shipped | completed | cancelled
  deliveryType: string    // delivery | pickup
  expireTime: string      // 支付截止时间（pending 时有值）
  payTime: string | null
  cancelTime: string | null
  createTime: string
  updateTime: string
}

/** 下单请求（仅创建待付款订单） */
export interface CreateOrderRequest {
  productId: number
  quantity?: number        // 默认1
  deliveryType?: string    // delivery | pickup，默认 delivery
}

/** 支付请求 */
export interface PayOrderRequest {
  payMethod: string        // balance | wechat
}

/** 订单分页 */
export interface OrderPage {
  records: OrderVO[]
  total: number
  current: number
  size: number
}

/** 订单状态映射（含标签 + 文字色 + 背景色） */
export const ORDER_STATUS_MAP: Record<string, { label: string; color: string; bg: string }> = {
  pending:   { label: '待付款',   color: '#F0A030', bg: '#FFF8E8' },
  paid:      { label: '已支付',   color: '#4A90D9', bg: '#EBF2FD' },
  shipped:   { label: '待收货',   color: '#2979FF', bg: '#E8F0FF' },
  completed: { label: '已完成',   color: '#8F9CAA', bg: '#F5F5F5' },
  cancelled: { label: '已取消',   color: '#E84B3C', bg: '#FFF0F0' },
}

export const DELIVERY_TYPE_MAP: Record<string, string> = {
  delivery: '配送',
  pickup: '自提',
}
