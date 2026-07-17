package com.linxian.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.linxian.entity.BannerEntity;
import com.linxian.entity.CategoryEntity;
import com.linxian.entity.ProductEntity;
import com.linxian.mapper.BannerMapper;
import com.linxian.mapper.CategoryMapper;
import com.linxian.mapper.ProductMapper;
import com.linxian.service.HomeService;
import com.linxian.vo.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class HomeServiceImpl implements HomeService {

    private final BannerMapper bannerMapper;
    private final CategoryMapper categoryMapper;
    private final ProductMapper productMapper;

    @Override
    public HomeDataVO getHomeData() {
        // 1. Banner：仅显示 is_show=1，按 sort_order 升序
        List<BannerEntity> banners = bannerMapper.selectList(
                new LambdaQueryWrapper<BannerEntity>()
                        .eq(BannerEntity::getIsShow, 1)
                        .orderByAsc(BannerEntity::getSortOrder));

        // 2. 分类入口：仅显示 is_show=1，按 sort_order 升序，最多4个
        List<CategoryEntity> categories = categoryMapper.selectList(
                new LambdaQueryWrapper<CategoryEntity>()
                        .eq(CategoryEntity::getIsShow, 1)
                        .orderByAsc(CategoryEntity::getSortOrder)
                        .last("LIMIT 4"));

        // 3. 商品列表：仅上架 status=1，按 sort_order 升序，前20
        List<ProductEntity> products = productMapper.selectList(
                new LambdaQueryWrapper<ProductEntity>()
                        .eq(ProductEntity::getStatus, 1)
                        .orderByAsc(ProductEntity::getSortOrder)
                        .last("LIMIT 20"));

        return HomeDataVO.builder()
                .banners(banners.stream().map(this::toBannerVO).collect(Collectors.toList()))
                .categories(categories.stream().map(this::toCategoryVO).collect(Collectors.toList()))
                .products(products.stream().map(this::toProductVO).collect(Collectors.toList()))
                .build();
    }

    private BannerVO toBannerVO(BannerEntity e) {
        return BannerVO.builder()
                .id(e.getId()).imageUrl(e.getImageUrl()).linkUrl(e.getLinkUrl())
                .sortOrder(e.getSortOrder()).build();
    }

    private CategoryVO toCategoryVO(CategoryEntity e) {
        return CategoryVO.builder()
                .id(e.getId()).name(e.getName()).icon(e.getIcon())
                .sortOrder(e.getSortOrder()).build();
    }

    private ProductVO toProductVO(ProductEntity e) {
        return ProductVO.builder()
                .id(e.getId()).name(e.getName()).price(e.getPrice())
                .description(e.getDescription()).stock(e.getStock()).sales(e.getSales())
                .mainImage(e.getMainImage()).images(e.getImages())
                .categoryId(e.getCategoryId()).sortOrder(e.getSortOrder()).build();
    }
}
