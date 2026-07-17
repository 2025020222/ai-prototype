package com.linxian.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@Schema(description = "Banner视图")
public class BannerVO {
    private Long id;
    private String imageUrl;
    private String linkUrl;
    private Integer sortOrder;
}
