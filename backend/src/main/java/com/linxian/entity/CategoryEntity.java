package com.linxian.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("t_category")
public class CategoryEntity {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String name;
    private String icon;
    /** 分类描述 */
    private String description;
    private Integer sortOrder;
    /** 是否显示：1是 0否 */
    private Integer isShow;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}
