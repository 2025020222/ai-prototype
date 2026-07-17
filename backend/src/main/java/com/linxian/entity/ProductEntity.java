package com.linxian.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@TableName("t_product")
public class ProductEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private BigDecimal price;
    private String description;
    private Integer stock;
    /** 库存预警阈值 */
    private Integer warning;
    /** 商品重量 */
    private BigDecimal weight;
    /** 单位（kg/g/斤） */
    private String unit;
    private Integer sales;
    /** 虚拟销量（运营可配展示值） */
    private Integer virtualSales;
    private String mainImage;
    /** 商品图片列表（JSON数组字符串） */
    private String images;
    /** 商品详情（富文本） */
    private String detail;
    /** 商品详情副文本（辅助描述：参数/用法/储存建议等，C端可见） */
    private String subDetail;
    /** 商家备注（仅管理员可见） */
    private String remark;
    /** 所属分类ID（NULL表示全品类） */
    private Long categoryId;
    private Integer sortOrder;
    /** 状态：1上架 0下架 */
    private Integer status;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
