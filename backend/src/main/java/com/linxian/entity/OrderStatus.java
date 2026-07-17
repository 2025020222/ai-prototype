package com.linxian.entity;

/**
 * 订单状态常量
 */
public final class OrderStatus {
    private OrderStatus() {}

    /** 待付款 — 已预扣库存，等待用户在15分钟内支付 */
    public static final String PENDING = "pending";
    /** 已支付 — 支付成功，等待发货或核销 */
    public static final String PAID = "paid";
    /** 已发货 — 等待用户确认收货 */
    public static final String SHIPPED = "shipped";
    /** 已完成 — 用户确认收货 或 管理员核销完成 */
    public static final String COMPLETED = "completed";
    /** 已取消 — 超时未支付 或 用户主动取消，库存已释放 */
    public static final String CANCELLED = "cancelled";
    /** 退款中 — 用户发起退款申请，等待管理员审核 */
    public static final String REFUNDING = "refunding";
    /** 已退款 — 管理员同意退款，金额已退回 */
    public static final String REFUNDED = "refunded";

    /**
     * 终结态集合：处于这些状态的订单允许软删除
     */
    public static boolean isTerminal(String status) {
        return COMPLETED.equals(status) || CANCELLED.equals(status) || REFUNDED.equals(status);
    }
}
