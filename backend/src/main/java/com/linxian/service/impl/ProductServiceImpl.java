package com.linxian.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.linxian.entity.CategoryEntity;
import com.linxian.entity.FavoriteEntity;
import com.linxian.entity.ProductEntity;
import com.linxian.mapper.CategoryMapper;
import com.linxian.mapper.FavoriteMapper;
import com.linxian.mapper.ProductMapper;
import com.linxian.service.ProductService;
import com.linxian.vo.ProductDetailVO;
import com.linxian.vo.ProductVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;
    private final FavoriteMapper favoriteMapper;

    @Override
    public Page<ProductVO> listProducts(Long categoryId, int page, int size) {
        // 构建查询条件：status=1（上架），可选分类筛选
        LambdaQueryWrapper<ProductEntity> wrapper = new LambdaQueryWrapper<ProductEntity>()
                .eq(ProductEntity::getStatus, 1)
                .orderByAsc(ProductEntity::getSortOrder);

        if (categoryId != null && categoryId > 0) {
            wrapper.eq(ProductEntity::getCategoryId, categoryId);
        }

        Page<ProductEntity> pageResult = productMapper.selectPage(
                new Page<>(page, size), wrapper);

        // 预加载分类名称映射
        Map<Long, String> catNameMap = buildCategoryNameMap();

        Page<ProductVO> voPage = new Page<>(page, size, pageResult.getTotal());
        voPage.setRecords(pageResult.getRecords().stream()
                .map(e -> toProductVO(e, catNameMap))
                .collect(Collectors.toList()));
        return voPage;
    }

    @Override
    public Page<ProductVO> listHotProducts(int page, int size) {
        LambdaQueryWrapper<ProductEntity> wrapper = new LambdaQueryWrapper<ProductEntity>()
                .eq(ProductEntity::getStatus, 1)
                .orderByDesc(ProductEntity::getSales);

        Page<ProductEntity> pageResult = productMapper.selectPage(
                new Page<>(page, size), wrapper);

        Map<Long, String> catNameMap = buildCategoryNameMap();

        Page<ProductVO> voPage = new Page<>(page, size, pageResult.getTotal());
        voPage.setRecords(pageResult.getRecords().stream()
                .map(e -> toProductVO(e, catNameMap))
                .collect(Collectors.toList()));
        return voPage;
    }

    private Map<Long, String> buildCategoryNameMap() {
        return categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(CategoryEntity::getId, CategoryEntity::getName, (a, b) -> a));
    }

    @Override
    public ProductDetailVO getProductDetail(Long productId, Long userId) {
        ProductEntity product = productMapper.selectById(productId);
        if (product == null) {
            return null;
        }

        // 获取分类名称
        String catName = "";
        if (product.getCategoryId() != null) {
            CategoryEntity cat = categoryMapper.selectById(product.getCategoryId());
            if (cat != null) {
                catName = cat.getName();
            }
        }

        // 判断是否收藏（仅登录用户查询）
        boolean isFavorited = false;
        if (userId != null) {
            isFavorited = favoriteMapper.selectCount(new LambdaQueryWrapper<FavoriteEntity>()
                    .eq(FavoriteEntity::getUserId, userId)
                    .eq(FavoriteEntity::getProductId, productId)) > 0;
        }

        return ProductDetailVO.builder()
                .id(product.getId())
                .name(product.getName())
                .price(product.getPrice())
                .description(product.getDescription())
                .stock(product.getStock())
                .sales(product.getSales())
                .mainImage(product.getMainImage())
                .images(product.getImages())
                .categoryId(product.getCategoryId())
                .categoryName(catName)
                .sortOrder(product.getSortOrder())
                .status(product.getStatus())
                .isFavorited(isFavorited)
                .build();
    }

    private ProductVO toProductVO(ProductEntity e, Map<Long, String> catNameMap) {
        String catName = "";
        if (e.getCategoryId() != null) {
            catName = catNameMap.getOrDefault(e.getCategoryId(), "");
        }
        return ProductVO.builder()
                .id(e.getId()).name(e.getName()).price(e.getPrice())
                .description(e.getDescription()).stock(e.getStock()).sales(e.getSales())
                .mainImage(e.getMainImage()).images(e.getImages())
                .categoryId(e.getCategoryId()).categoryName(catName)
                .sortOrder(e.getSortOrder()).build();
    }
}
