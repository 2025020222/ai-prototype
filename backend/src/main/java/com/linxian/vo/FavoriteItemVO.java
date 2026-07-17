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
@Schema(description = "收藏列表项")
public class FavoriteItemVO {

    @Schema(description = "收藏记录ID")
    private Long favoriteId;

    @Schema(description = "商品ID")
    private Long productId;

    @Schema(description = "商品名称")
    private String productName;

    @Schema(description = "商品价格")
    private BigDecimal productPrice;

    @Schema(description = "商品主图")
    private String productImg;

    @Schema(description = "商品库存")
    private Integer productStock;

    @Schema(description = "商品状态 1:上架 0:下架")
    private Integer productStatus;

    @Schema(description = "收藏时间")
    private LocalDateTime favoriteTime;
}
