package com.linxian.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_order")
public class OrderEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String orderNo;
    private Long userId;

    // ====== 收货人信息（v7 新增） ======
    private String receiverName;
    private String receiverPhone;
    private String address;
    private String pickupStore;

    // ====== 商品信息 ======
    private Long productId;
    private String productName;
    private String productImage;
    private Integer quantity;
    private BigDecimal amount;

    // ====== 支付信息 ======
    /** 支付方式：balance / wechat */
    private String payMethod;
    /**
     * 订单状态：
     * pending   - 待付款（已预扣库存，15分钟支付窗口）
     * paid      - 已支付
     * shipped   - 已发货/待收货
     * completed - 已完成
     * cancelled - 已取消（超时/用户取消，库存已释放）
     * refunding - 退款中（v7 新增）
     * refunded  - 已退款（v7 新增）
     */
    private String status;
    /** 退款前状态（驳回退款时恢复，v7 新增） */
    private String previousStatus;
    /** 软删除标记：0正常 1已删除（v7 新增） */
    private Integer deleted;
    /** 支付截止时间（创建时间 + 15分钟） */
    private LocalDateTime expireTime;
    /** 支付时间 */
    private LocalDateTime payTime;
    /** 取消时间 */
    private LocalDateTime cancelTime;

    // ====== 配送信息 ======
    /** 配送方式：delivery(配送) / pickup(自提) */
    private String deliveryType;
    /** 物流单号（v7 新增） */
    private String logisticsNo;
    /** 物流公司（v7 新增） */
    private String logisticsCompany;
    /** 发货时间（v7 新增） */
    private LocalDateTime shipTime;

    // ====== 核销信息（v7 新增） ======
    /** 核销人ID */
    private Long verifierId;
    /** 核销时间 */
    private LocalDateTime verifyTime;

    // ====== 退款信息（v7 新增） ======
    /** 退款原因（用户填写） */
    private String refundReason;
    /** 驳回退款原因（管理员填写） */
    private String refundRejectReason;
    /** 退款处理时间 */
    private LocalDateTime refundTime;
    /** 退款审核人ID */
    private Long refundOperatorId;

    // ====== 时间字段 ======
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
