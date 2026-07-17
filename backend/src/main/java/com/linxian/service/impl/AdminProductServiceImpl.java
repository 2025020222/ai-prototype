package com.linxian.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.linxian.common.PageResult;
import com.linxian.dto.CreateProductRequest;
import com.linxian.dto.UpdateProductRequest;
import com.linxian.entity.CategoryEntity;
import com.linxian.entity.OrderEntity;
import com.linxian.entity.ProductEntity;
import com.linxian.mapper.CategoryMapper;
import com.linxian.mapper.OrderMapper;
import com.linxian.mapper.ProductMapper;
import com.linxian.service.AdminProductService;
import com.linxian.vo.AdminProductVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.util.Arrays;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * B端-商品管理 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AdminProductServiceImpl implements AdminProductService {

    private final ProductMapper productMapper;
    private final CategoryMapper categoryMapper;
    private final OrderMapper orderMapper;

    /** 未完成订单状态：存在这些状态的订单时不允许删除商品 */
    private static final List<String> UNFINISHED_ORDER_STATUS = Arrays.asList("pending", "paid");

    @Override
    public PageResult<AdminProductVO> listProducts(String keyword, Long categoryId, int page, int size) {
        Page<ProductEntity> pageParam = new Page<>(page, size);
        IPage<ProductEntity> result = productMapper.selectAdminProductPage(pageParam, keyword, categoryId);

        // 预加载分类名称映射
        Map<Long, String> catNameMap = buildCategoryNameMap();

        List<AdminProductVO> voList = result.getRecords().stream()
                .map(e -> toAdminProductVO(e, catNameMap))
                .collect(Collectors.toList());

        return new PageResult<>(voList, result.getTotal(), result.getCurrent(), result.getSize(), result.getPages());
    }

    @Override
    public AdminProductVO create(CreateProductRequest req) {
        ProductEntity entity = buildEntityFromCreate(req);
        productMapper.insert(entity);
        log.info("管理员新增商品: id={}, name={}", entity.getId(), entity.getName());
        return getAdminProductVO(entity.getId());
    }

    @Override
    public AdminProductVO update(UpdateProductRequest req) {
        ProductEntity entity = productMapper.selectById(req.getProductId());
        if (entity == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        applyUpdateToEntity(req, entity);
        productMapper.updateById(entity);
        log.info("管理员编辑商品: id={}, name={}", entity.getId(), entity.getName());
        return getAdminProductVO(entity.getId());
    }

    @Override
    public void toggleStatus(Long productId, Integer status) {
        ProductEntity entity = productMapper.selectById(productId);
        if (entity == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        entity.setStatus(status);
        productMapper.updateById(entity);
        log.info("管理员切换商品状态: id={}, status={}", productId, status == 1 ? "上架" : "下架");
    }

    @Override
    public void updateSortOrder(Long productId, Integer sortOrder) {
        ProductEntity entity = productMapper.selectById(productId);
        if (entity == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        entity.setSortOrder(sortOrder);
        productMapper.updateById(entity);
    }

    @Override
    public void updateVirtualSales(Long productId, Integer virtualSales) {
        ProductEntity entity = productMapper.selectById(productId);
        if (entity == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        entity.setVirtualSales(virtualSales);
        productMapper.updateById(entity);
    }

    @Override
    public void delete(Long productId) {
        ProductEntity entity = productMapper.selectById(productId);
        if (entity == null) {
            throw new IllegalArgumentException("商品不存在");
        }
        productMapper.deleteById(productId);
        log.info("管理员删除商品: id={}, name={}", productId, entity.getName());
    }

    @Override
    public Map<String, Object> checkDeletable(Long productId) {
        long unfinishedCount = orderMapper.selectCount(
                new LambdaQueryWrapper<OrderEntity>()
                        .eq(OrderEntity::getProductId, productId)
                        .in(OrderEntity::getStatus, UNFINISHED_ORDER_STATUS)
        );

        boolean deletable = unfinishedCount == 0;
        String reason = deletable ? "" : "该商品存在 " + unfinishedCount + " 笔未完成订单";
        Map<String, Object> result = new java.util.HashMap<>();
        result.put("deletable", deletable);
        result.put("reason", reason);
        return result;
    }

    // ==================== 私有方法 ====================

    private Map<Long, String> buildCategoryNameMap() {
        return categoryMapper.selectList(null).stream()
                .collect(Collectors.toMap(CategoryEntity::getId, CategoryEntity::getName, (a, b) -> a));
    }

    private AdminProductVO getAdminProductVO(Long productId) {
        ProductEntity entity = productMapper.selectById(productId);
        return toAdminProductVO(entity, buildCategoryNameMap());
    }

    private AdminProductVO toAdminProductVO(ProductEntity e, Map<Long, String> catNameMap) {
        String catName = "";
        if (e.getCategoryId() != null) {
            catName = catNameMap.getOrDefault(e.getCategoryId(), "");
        }
        return AdminProductVO.builder()
                .id(e.getId())
                .name(e.getName())
                .price(e.getPrice())
                .description(e.getDescription())
                .stock(e.getStock())
                .warning(e.getWarning())
                .weight(e.getWeight())
                .unit(e.getUnit())
                .sales(e.getSales())
                .virtualSales(e.getVirtualSales())
                .sortOrder(e.getSortOrder())
                .status(e.getStatus())
                .mainImage(e.getMainImage())
                .images(e.getImages())
                .detail(e.getDetail())
                .subDetail(e.getSubDetail())
                .remark(e.getRemark())
                .categoryId(e.getCategoryId())
                .categoryName(catName)
                .createTime(e.getCreateTime())
                .updateTime(e.getUpdateTime())
                .build();
    }

    private ProductEntity buildEntityFromCreate(CreateProductRequest req) {
        ProductEntity entity = new ProductEntity();
        applyCommonFields(req, entity);
        return entity;
    }

    private void applyUpdateToEntity(UpdateProductRequest req, ProductEntity entity) {
        entity.setId(req.getProductId());
        applyCommonFields(req, entity);
    }

    /** 将请求体中的通用字段复用到 Entity */
    private void applyCommonFields(Object req, ProductEntity entity) {
        if (req instanceof CreateProductRequest) {
            CreateProductRequest c = (CreateProductRequest) req;
            entity.setName(c.getName());
            entity.setCategoryId(c.getCategoryId());
            entity.setDescription(c.getDescription());
            entity.setPrice(c.getPrice());
            entity.setStock(c.getStock());
            entity.setWarning(c.getWarning() != null ? c.getWarning() : 0);
            entity.setWeight(c.getWeight() != null ? c.getWeight() : java.math.BigDecimal.ZERO);
            entity.setUnit(c.getUnit() != null ? c.getUnit() : "kg");
            entity.setVirtualSales(c.getVirtualSales() != null ? c.getVirtualSales() : 0);
            entity.setSortOrder(c.getSortOrder() != null ? c.getSortOrder() : 0);
            entity.setStatus(c.getStatus() != null ? c.getStatus() : 1);
            entity.setMainImage(c.getMainImage());
            entity.setImages(c.getImages());
            entity.setDetail(c.getDetail());
            entity.setSubDetail(c.getSubDetail() != null ? c.getSubDetail() : "");
            entity.setRemark(c.getRemark());
            entity.setSales(0);
        } else if (req instanceof UpdateProductRequest) {
            UpdateProductRequest u = (UpdateProductRequest) req;
            entity.setName(u.getName());
            entity.setCategoryId(u.getCategoryId());
            entity.setDescription(u.getDescription());
            entity.setPrice(u.getPrice());
            entity.setStock(u.getStock());
            entity.setWarning(u.getWarning() != null ? u.getWarning() : 0);
            entity.setWeight(u.getWeight() != null ? u.getWeight() : java.math.BigDecimal.ZERO);
            entity.setUnit(u.getUnit() != null ? u.getUnit() : "kg");
            entity.setVirtualSales(u.getVirtualSales() != null ? u.getVirtualSales() : 0);
            entity.setSortOrder(u.getSortOrder() != null ? u.getSortOrder() : 0);
            entity.setStatus(u.getStatus() != null ? u.getStatus() : 1);
            entity.setMainImage(u.getMainImage());
            entity.setImages(u.getImages());
            entity.setDetail(u.getDetail());
            entity.setSubDetail(u.getSubDetail() != null ? u.getSubDetail() : "");
            entity.setRemark(u.getRemark());
        }
    }
}
