package com.linxian.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 标记发货请求
 */
@Data
@Schema(description = "标记发货请求")
public class ShipOrderRequest {

    @NotNull(message = "订单ID不能为空")
    @Schema(description = "订单ID", example = "1")
    private Long orderId;

    @NotBlank(message = "物流公司不能为空")
    @Schema(description = "物流公司", example = "顺丰速运")
    private String logisticsCompany;

    @NotBlank(message = "物流单号不能为空")
    @Schema(description = "物流单号", example = "SF1234567890")
    private String logisticsNo;
}
