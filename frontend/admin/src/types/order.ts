/** B端-订单视图 */
export interface AdminOrder {
  id: number
  orderNo: string
  userId: number
  userName: string
  receiverName: string
  receiverPhone: string
  address: string
  pickupStore: string
  productId: number
  productName: string
  productImage: string
  quantity: number
  amount: number
  payMethod: string
  status: string
  previousStatus: string
  deleted: number
  deliveryType: string
  logisticsNo: string
  logisticsCompany: string
  shipTime: string | null
  verifierId: number | null
  verifierName: string
  verifyTime: string | null
  refundReason: string
  refundRejectReason: string
  refundTime: string | null
  refundOperatorId: number | null
  refundOperatorName: string
  expireTime: string | null
  payTime: string | null
  cancelTime: string | null
  createTime: string
  updateTime: string
}

/** 订单列表查询参数 */
export interface OrderListParams {
  keyword?: string
  receiver?: string
  status?: string
  deliveryType?: string
  deleted?: number
  page?: number
  size?: number
}

/** 发货表单 */
export interface ShipFormData {
  orderId: number
  logisticsCompany: string
  logisticsNo: string
}

/** 状态选项 */
export interface StatusOption {
  key: string
  label: string
  count?: number
}

/** 物流公司选项 */
export const LOGISTICS_COMPANIES = [
  '顺丰速运',
  '中通快递',
  '圆通速递',
  '韵达快递',
  '京东物流',
  '极兔速递',
  '申通快递',
  'EMS',
]

/** 状态标签映射：status → { label, color } */
export const STATUS_MAP: Record<string, { label: string; color: string }> = {
  pending: { label: '待付款', color: '#e6a23c' },
  paid: { label: '已支付', color: '#409eff' },
  shipped: { label: '待收货', color: '#67c23a' },
  completed: { label: '已完成', color: '#909399' },
  cancelled: { label: '已取消', color: '#f56c6c' },
  refunding: { label: '退款中', color: '#f56c6c' },
  refunded: { label: '已退款', color: '#606266' },
}

/**
 * 获取展示用的状态标签（合并 deliveryType 信息）
 * paid + delivery → "待发货"
 * paid + pickup  → "待核销"
 */
export function getDisplayStatus(order: AdminOrder): { label: string; color: string } {
  if (order.status === 'paid' && order.deliveryType === 'delivery') {
    return { label: '待发货', color: '#409eff' }
  }
  if (order.status === 'paid' && order.deliveryType === 'pickup') {
    return { label: '待核销', color: '#e6a23c' }
  }
  return STATUS_MAP[order.status] || { label: order.status, color: '#909399' }
}
