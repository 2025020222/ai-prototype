package com.linxian.service;

import com.linxian.service.impl.AdminOrderServiceImpl;
import com.linxian.common.PageResult;
import com.linxian.dto.ShipOrderRequest;
import com.linxian.vo.AdminOrderVO;

/**
 * B端-订单管理 Service
 * <p>
 * 提供订单列表查询、详情查看、自提核销、标记发货、退款审核、软删除。
 * 本期暂不校验 admin 角色（完整登录在 PRD §5.10 实现）。
 *
 * @see AdminOrderServiceImpl
 */
public interface AdminOrderService {

    /**
     * 订单列表（分页 + 多条件筛选）
     * @param keyword  关键词（模糊匹配订单号/收货人）
     * @param receiver 收货人姓名
     * @param status   订单状态
     * @param deliveryType 配送方式
     * @param deleted  软删除标记
     * @param page     页码
     * @param size     每页条数
     */
    PageResult<AdminOrderVO> listOrders(String keyword, String receiver, String status,
                                        String deliveryType, Integer deleted, int page, int size);

    /**
     * 订单详情
     */
    AdminOrderVO getDetail(Long orderId);

    /**
     * 自提核销
     * <p>校验：status=paid + deliveryType=pickup，成功后 status→completed
     */
    void verifyOrder(Long orderId, Long operatorId);

    /**
     * 标记发货
     * <p>校验：status=paid + deliveryType=delivery，成功后写入物流信息 + status→shipped
     */
    void shipOrder(ShipOrderRequest req, Long operatorId);

    /**
     * 同意退款
     * <p>校验：status=refunding，成功后 status→refunded + 余额退回（原路）
     */
    void approveRefund(Long orderId, Long operatorId);

    /**
     * 驳回退款
     * <p>校验：status=refunding，成功后 status→previousStatus + 写入驳回原因
     */
    void rejectRefund(Long orderId, String reason, Long operatorId);

    /**
     * 软删除订单
     * <p>校验：status 必须为终结态（completed/cancelled/refunded），设置 deleted=1
     */
    void softDelete(Long orderId);
}
