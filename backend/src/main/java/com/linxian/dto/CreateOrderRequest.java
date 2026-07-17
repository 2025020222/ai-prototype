package com.linxian.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import javax.validation.constraints.NotNull;

@Data
@Schema(description = "下单请求（仅创建待付款订单，不执行支付）")
public class CreateOrderRequest {
    @NotNull(message = "商品ID不能为空")
    @Schema(description = "商品ID", example = "1")
    private Long productId;
    /** 当前阶段固定为1 */
    @Schema(description = "购买数量，默认1", example = "1")
    private Integer quantity = 1;
    /** 配送方式：delivery(配送) / pickup(自提) */
    @Schema(description = "配送方式：delivery / pickup", example = "delivery")
    private String deliveryType = "delivery";
}
