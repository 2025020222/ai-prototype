package com.linxian.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * B端商品列表视图对象（含完整管理字段）
 */
@Data
@Builder
@Schema(description = "B端商品视图")
public class AdminProductVO {

    @Schema(description = "商品ID")
    private Long id;

    @Schema(description = "商品名称")
    private String name;

    @Schema(description = "商品价格")
    private BigDecimal price;

    @Schema(description = "商品简介")
    private String description;

    @Schema(description = "库存")
    private Integer stock;

    @Schema(description = "库存预警阈值")
    private Integer warning;

    @Schema(description = "商品重量")
    private BigDecimal weight;

    @Schema(description = "单位")
    private String unit;

    @Schema(description = "真实销量")
    private Integer sales;

    @Schema(description = "虚拟销量")
    private Integer virtualSales;

    @Schema(description = "排序值")
    private Integer sortOrder;

    @Schema(description = "上架状态：1上架 0下架")
    private Integer status;

    @Schema(description = "商品主图URL")
    private String mainImage;

    @Schema(description = "商品相册")
    private String images;

    @Schema(description = "商品详情")
    private String detail;

    @Schema(description = "商品详情副文本")
    private String subDetail;

    @Schema(description = "商家备注")
    private String remark;

    @Schema(description = "所属分类ID")
    private Long categoryId;

    @Schema(description = "分类名称")
    private String categoryName;

    @Schema(description = "创建时间")
    private LocalDateTime createTime;

    @Schema(description = "更新时间")
    private LocalDateTime updateTime;
}
