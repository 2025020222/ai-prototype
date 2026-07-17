package com.linxian.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.math.BigDecimal;

@Data
@Builder
@Schema(description = "商品视图")
public class ProductVO {
    private Long id;
    private String name;
    private BigDecimal price;
    private String description;
    private Integer stock;
    private Integer sales;
    private String mainImage;
    private String images;
    private Long categoryId;
    private String categoryName;
    private Integer sortOrder;
}
