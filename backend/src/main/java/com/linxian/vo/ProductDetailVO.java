package com.linxian.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
@Schema(description = "商品详情视图（含收藏状态）")
public class ProductDetailVO {
    private Long id;
    private String name;
    private BigDecimal price;
    private String description;
    private Integer stock;
    private Integer sales;
    private String mainImage;
    /** 多图，管道分隔 */
    private String images;
    private Long categoryId;
    private String categoryName;
    private Integer sortOrder;
    /** 商品状态：1上架 0下架 */
    private Integer status;
    /** 当前用户是否已收藏（未登录时固定false） */
    private Boolean isFavorited;
}
