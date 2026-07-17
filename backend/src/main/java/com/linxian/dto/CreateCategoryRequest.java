package com.linxian.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 新增分类请求体
 */
@Data
@Schema(description = "新增分类请求")
public class CreateCategoryRequest {

    @NotBlank(message = "分类名称不能为空")
    @Schema(description = "分类名称", example = "水果生鲜", required = true)
    private String name;

    @Schema(description = "分类图标（URL或emoji）", example = "🍎")
    private String icon;

    @Schema(description = "分类描述", example = "新鲜水果蔬菜等生鲜产品")
    private String description;

    @Schema(description = "排序值", example = "1")
    private Integer sortOrder;

    @NotNull(message = "请设置是否显示")
    @Schema(description = "是否显示：1是 0否", example = "0", required = true)
    private Integer isShow;
}
