package com.linxian.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data
@Builder
@Schema(description = "首页聚合数据视图")
public class HomeDataVO {
    private List<BannerVO> banners;
    private List<CategoryVO> categories;
    private List<ProductVO> products;
}
