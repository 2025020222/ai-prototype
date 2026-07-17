import request from './request'
import type { CreateOrderRequest, PayOrderRequest, OrderVO, OrderPage } from '../types/product'

export const orderApi = {
  /** 阶段一：创建待付款订单（预扣库存，返回订单含 expireTime） */
  createOrder(data: CreateOrderRequest) {
    return request.post<any, { code: number; data: OrderVO; message: string }>(
      '/order/create',
      data
    )
  },

  /** 阶段二：支付订单 */
  payOrder(orderId: number, data: PayOrderRequest) {
    return request.post<any, { code: number; data: OrderVO; message: string }>(
      `/order/${orderId}/pay`,
      data
    )
  },

  /** 取消订单 */
  cancelOrder(orderId: number) {
    return request.post<any, { code: number; data: OrderVO; message: string }>(
      `/order/${orderId}/cancel`
    )
  },

  /** 确认收货（仅 shipped→completed） */
  confirmOrder(orderId: number) {
    return request.post<any, { code: number; data: OrderVO; message: string }>(
      `/order/${orderId}/confirm`
    )
  },

  /** 订单列表（支持按状态筛选，多状态逗号分隔如 "paid,shipped,completed"） */
  listOrders(status?: string, page = 1, size = 20) {
    return request.get<any, { code: number; data: OrderPage; message: string; count: number }>(
      '/order/list',
      { params: { status, page, size } }
    )
  },

  /** 订单详情 */
  getOrderDetail(orderId: number) {
    return request.get<any, { code: number; data: OrderVO; message: string }>(
      `/order/${orderId}`
    )
  },
}
