package com.linxian.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import javax.validation.constraints.NotBlank;

@Data
@Schema(description = "支付请求")
public class PayOrderRequest {
    @NotBlank(message = "支付方式不能为空")
    @Schema(description = "支付方式：balance / wechat", example = "balance")
    private String payMethod;
}
