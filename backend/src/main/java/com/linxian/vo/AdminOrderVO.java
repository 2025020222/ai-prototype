package com.linxian.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * B端-订单管理视图（完整字段，一次查询返回）
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "B端订单视图")
public class AdminOrderVO {

    @Schema(description = "订单ID")
    private Long id;

    @Schema(description = "订单号（LX开头）")
    private String orderNo;

    // ====== 用户信息 ======
    @Schema(description = "下单用户ID")
    private Long userId;

    @Schema(description = "下单用户昵称（JOIN t_user）")
    private String userName;

    // ====== 收货人信息 ======
    @Schema(description = "收货人姓名")
    private String receiverName;

    @Schema(description = "收货人手机号（脱敏：138****0000）")
    private String receiverPhone;

    @Schema(description = "收货地址（配送场景）")
    private String address;

    @Schema(description = "取货门店（自提场景）")
    private String pickupStore;

    // ====== 商品信息（快照） ======
    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品主图URL")
    private String productImage;

    @Schema(description = "购买数量")
    private Integer quantity;

    @Schema(description = "订单金额")
    private BigDecimal amount;

    // ====== 支付信息 ======
    @Schema(description = "支付方式：balance/wechat")
    private String payMethod;

    @Schema(description = "订单状态")
    private String status;

    @Schema(description = "退款前状态（驳回时恢复）")
    private String previousStatus;

    @Schema(description = "软删除标记：0正常 1已删除")
    private Integer deleted;

    // ====== 配送信息 ======
    @Schema(description = "配送方式：delivery/pickup")
    private String deliveryType;

    @Schema(description = "物流单号")
    private String logisticsNo;

    @Schema(description = "物流公司")
    private String logisticsCompany;

    @Schema(description = "发货时间")
    private LocalDateTime shipTime;

    // ====== 核销信息 ======
    @Schema(description = "核销人ID")
    private Long verifierId;

    @Schema(description = "核销人昵称（JOIN t_user）")
    private String verifierName;

    @Schema(description = "核销时间")
    private LocalDateTime verifyTime;

    // ====== 退款信息 ======
    @Schema(description = "退款原因（用户填写）")
    private String refundReason;

    @Schema(description = "驳回退款原因（管理员填写）")
    private String refundRejectReason;

    @Schema(description = "退款处理时间")
    private LocalDateTime refundTime;

    @Schema(description = "退款审核人ID")
    private Long refundOperatorId;

    @Schema(description = "退款审核人昵称（JOIN t_user）")
    private String refundOperatorName;

    // ====== 时间信息 ======
    @Schema(description = "支付截止时间")
    private LocalDateTime expireTime;

    @Schema(description = "支付时间")
    private LocalDateTime payTime;

    @Schema(description = "取消时间")
    private LocalDateTime cancelTime;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
