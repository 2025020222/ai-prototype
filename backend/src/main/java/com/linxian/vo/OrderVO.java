package com.linxian.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Schema(description = "C端订单视图")
public class OrderVO {
    private Long id;
    private String orderNo;
    private Long userId;
    private Long productId;
    private String productName;
    private String productImage;
    private Integer quantity;
    private BigDecimal amount;
    private String payMethod;
    private String status;
    /** 配送方式：delivery(配送) / pickup(自提) */
    private String deliveryType;

    // ====== v7 新增：收货人信息 ======
    private String receiverName;
    private String receiverPhone;
    private String address;
    private String pickupStore;

    // ====== v7 新增：物流信息 ======
    private String logisticsNo;
    private String logisticsCompany;
    private LocalDateTime shipTime;

    // ====== v7 新增：核销时间 ======
    private LocalDateTime verifyTime;

    // ====== v7 新增：退款信息 ======
    private String refundReason;
    private String refundRejectReason;
    private LocalDateTime refundTime;

    /** 支付截止时间（仅 pending 状态有意义） */
    private LocalDateTime expireTime;
    /** 支付时间 */
    private LocalDateTime payTime;
    /** 取消时间 */
    private LocalDateTime cancelTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
