import request from './request'
import type { AdminOrder, OrderListParams, StatusOption, ShipFormData } from '@/types/order'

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

/** 订单列表 */
export function getOrderList(params: OrderListParams): Promise<ApiResponse<PageData<AdminOrder>>> {
  return request.get('/admin/order/list', { params })
}

/** 订单详情 */
export function getOrderDetail(orderId: number): Promise<ApiResponse<AdminOrder>> {
  return request.get('/admin/order/detail', { params: { orderId } })
}

/** 核销自提订单 */
export function verifyOrder(orderId: number): Promise<ApiResponse<null>> {
  return request.post('/admin/order/verify', null, { params: { orderId } })
}

/** 标记发货 */
export function shipOrder(data: ShipFormData): Promise<ApiResponse<null>> {
  return request.put('/admin/order/ship', data)
}

/** 同意退款 */
export function approveRefund(orderId: number): Promise<ApiResponse<null>> {
  return request.post('/admin/order/refund/approve', null, { params: { orderId } })
}

/** 驳回退款 */
export function rejectRefund(orderId: number, reason: string): Promise<ApiResponse<null>> {
  return request.post('/admin/order/refund/reject', null, { params: { orderId, reason } })
}

/** 软删除订单 */
export function deleteOrder(orderId: number): Promise<ApiResponse<null>> {
  return request.put('/admin/order/delete', null, { params: { orderId } })
}

/** 获取状态选项 */
export function getStatusOptions(): Promise<ApiResponse<StatusOption[]>> {
  return request.get('/admin/order/status-options')
}
