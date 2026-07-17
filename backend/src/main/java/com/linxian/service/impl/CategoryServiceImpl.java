package com.linxian.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.linxian.dto.CreateCategoryRequest;
import com.linxian.dto.UpdateCategoryRequest;
import com.linxian.entity.CategoryEntity;
import com.linxian.mapper.CategoryMapper;
import com.linxian.service.CategoryService;
import com.linxian.vo.AdminCategoryVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * B端-分类管理 Service 实现
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class CategoryServiceImpl implements CategoryService {

    private final CategoryMapper categoryMapper;

    @Override
    public List<AdminCategoryVO> listAll() {
        List<CategoryEntity> entities = categoryMapper.selectList(
                new LambdaQueryWrapper<CategoryEntity>()
                        .orderByAsc(CategoryEntity::getSortOrder)
                        .orderByAsc(CategoryEntity::getId));

        List<AdminCategoryVO> vos = new ArrayList<>();
        for (CategoryEntity e : entities) {
            int productCount = categoryMapper.countProductsByCategoryId(e.getId());
            vos.add(toVO(e, productCount));
        }
        return vos;
    }

    @Override
    @Transactional
    public AdminCategoryVO create(CreateCategoryRequest req) {
        CategoryEntity entity = new CategoryEntity();
        entity.setName(req.getName());
        entity.setIcon(req.getIcon() != null ? req.getIcon() : "");
        entity.setDescription(req.getDescription() != null ? req.getDescription() : "");
        entity.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : 0);
        entity.setIsShow(req.getIsShow() != null ? req.getIsShow() : 0);
        categoryMapper.insert(entity);

        log.info("新增分类: id={}, name={}", entity.getId(), entity.getName());
        return toVO(entity, 0);
    }

    @Override
    @Transactional
    public AdminCategoryVO update(UpdateCategoryRequest req) {
        CategoryEntity entity = categoryMapper.selectById(req.getId());
        if (entity == null) {
            throw new RuntimeException("分类不存在");
        }

        entity.setName(req.getName());
        entity.setIcon(req.getIcon() != null ? req.getIcon() : "");
        entity.setDescription(req.getDescription() != null ? req.getDescription() : "");
        entity.setSortOrder(req.getSortOrder() != null ? req.getSortOrder() : entity.getSortOrder());
        entity.setIsShow(req.getIsShow());
        categoryMapper.updateById(entity);

        log.info("编辑分类: id={}, name={}", entity.getId(), entity.getName());
        int productCount = categoryMapper.countProductsByCategoryId(entity.getId());
        return toVO(entity, productCount);
    }

    @Override
    @Transactional
    public void toggleShow(Long categoryId, Integer isShow) {
        CategoryEntity entity = categoryMapper.selectById(categoryId);
        if (entity == null) {
            throw new RuntimeException("分类不存在");
        }
        entity.setIsShow(isShow);
        categoryMapper.updateById(entity);
        log.info("切换分类显示: id={}, isShow={}", categoryId, isShow);
    }

    @Override
    @Transactional
    public void updateSortOrder(Long categoryId, Integer sortOrder) {
        CategoryEntity entity = categoryMapper.selectById(categoryId);
        if (entity == null) {
            throw new RuntimeException("分类不存在");
        }
        entity.setSortOrder(sortOrder);
        categoryMapper.updateById(entity);
    }

    @Override
    public Map<String, Object> checkDeletable(Long categoryId) {
        int count = categoryMapper.countProductsByCategoryId(categoryId);
        boolean deletable = count == 0;
        String reason = deletable ? "" : "该分类下存在 " + count + " 个商品，请先移除或转移商品分类";

        Map<String, Object> result = new HashMap<>();
        result.put("deletable", deletable);
        result.put("reason", reason);
        result.put("productCount", count);
        return result;
    }

    @Override
    @Transactional
    public void delete(Long categoryId) {
        categoryMapper.deleteById(categoryId);
        log.info("删除分类: id={}", categoryId);
    }

    // ==================== 工具方法 ====================

    private AdminCategoryVO toVO(CategoryEntity e, int productCount) {
        return AdminCategoryVO.builder()
                .id(e.getId())
                .name(e.getName())
                .icon(e.getIcon())
                .description(e.getDescription())
                .sortOrder(e.getSortOrder())
                .isShow(e.getIsShow())
                .productCount(productCount)
                .createTime(e.getCreateTime())
                .updateTime(e.getUpdateTime())
                .build();
    }
}
