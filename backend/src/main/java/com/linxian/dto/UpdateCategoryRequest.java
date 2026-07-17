package com.linxian.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 编辑分类请求体
 */
@Data
@Schema(description = "编辑分类请求")
public class UpdateCategoryRequest {

    @NotNull(message = "分类ID不能为空")
    @Schema(description = "分类ID", required = true)
    private Long id;

    @NotBlank(message = "分类名称不能为空")
    @Schema(description = "分类名称", required = true)
    private String name;

    @Schema(description = "分类图标")
    private String icon;

    @Schema(description = "分类描述")
    private String description;

    @Schema(description = "排序值")
    private Integer sortOrder;

    @NotNull(message = "请设置是否显示")
    @Schema(description = "是否显示", required = true)
    private Integer isShow;
}
