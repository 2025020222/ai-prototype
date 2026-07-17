package com.linxian.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.Min;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * B端-编辑商品请求体。比 CreateProductRequest 多了 productId。
 */
@Data
@Schema(description = "编辑商品请求")
public class UpdateProductRequest {

    @NotNull(message = "商品ID不能为空")
    @Schema(description = "商品ID", example = "1", required = true)
    private Long productId;

    @NotBlank(message = "商品名称不能为空")
    @Schema(description = "商品名称", example = "新疆阿克苏冰糖心苹果", required = true)
    private String name;

    @NotNull(message = "商品分类不能为空")
    @Schema(description = "商品分类ID", example = "1", required = true)
    private Long categoryId;

    @Schema(description = "商品简介", example = "脆甜多汁·产地直发")
    private String description;

    @NotNull(message = "价格不能为空")
    @DecimalMin(value = "0.01", message = "价格需为大于0的数字")
    @Schema(description = "商品价格", example = "29.90", required = true)
    private BigDecimal price;

    @NotNull(message = "库存不能为空")
    @Min(value = 0, message = "库存不能为负数")
    @Schema(description = "商品库存", example = "120", required = true)
    private Integer stock;

    @Schema(description = "库存预警阈值", example = "10")
    private Integer warning;

    @Schema(description = "商品重量", example = "5.0")
    private BigDecimal weight;

    @Schema(description = "单位（kg/g/斤）", example = "斤")
    private String unit;

    @Schema(description = "虚拟销量", example = "1560")
    private Integer virtualSales;

    @Min(value = 0, message = "排序值不能为负数")
    @Schema(description = "排序值（越小越靠前）", example = "1")
    private Integer sortOrder;

    @Schema(description = "上架状态：1上架 0下架", example = "1")
    private Integer status;

    @Schema(description = "商品主图URL", example = "https://example.com/img/apple.jpg")
    private String mainImage;

    @Schema(description = "商品相册（多图JSON数组字符串）", example = "[\"url1\",\"url2\"]")
    private String images;

    @Schema(description = "商品详情（富文本）", example = "<p>新疆阿克苏苹果...</p>")
    private String detail;

    @Schema(description = "商品详情副文本（辅助描述）", example = "食用方法：建议削皮后食用，冷藏更佳")
    private String subDetail;

    @Schema(description = "商家备注（仅管理员可见）", example = "本周主推")
    private String remark;
}
