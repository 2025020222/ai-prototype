package com.linxian.service;

import com.linxian.common.PageResult;
import com.linxian.dto.CreateOrderRequest;
import com.linxian.vo.OrderVO;

public interface OrderService {
    /**
     * 阶段一：创建待付款订单（预扣库存，设置15分钟支付窗口）
     * @return 订单信息（含 expireTime + orderId）
     */
    OrderVO createOrder(Long userId, CreateOrderRequest req);

    /**
     * 阶段二：对待付款订单执行支付
     * @param orderId 订单ID
     * @param payMethod 支付方式：balance / wechat
     * @return 更新后的订单信息
     */
    OrderVO payOrder(Long userId, Long orderId, String payMethod);

    /** 用户主动取消订单（仅 pending 状态可取消） */
    OrderVO cancelOrder(Long userId, Long orderId);

    /** 用户确认收货（仅 shipped 状态可操作） */
    OrderVO confirmReceive(Long userId, Long orderId);

    /** 用户发起退款申请（仅 paid/shipped/completed 状态可发起，状态变为 refunding） */
    OrderVO requestRefund(Long userId, Long orderId, String reason);

    /** 查询用户订单列表（支持按状态筛选，逗号分隔多状态） */
    PageResult<OrderVO> listOrders(Long userId, String status, int page, int size);

    /** 查询订单详情 */
    OrderVO getOrderDetail(Long userId, Long orderId);

    /** 系统定时任务：取消所有超时未支付订单并释放库存 */
    int cancelTimeoutOrders();
}
