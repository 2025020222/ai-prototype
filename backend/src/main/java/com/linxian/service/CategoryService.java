package com.linxian.service;

import com.linxian.dto.CreateCategoryRequest;
import com.linxian.dto.UpdateCategoryRequest;
import com.linxian.vo.AdminCategoryVO;

import java.util.List;
import java.util.Map;

/**
 * B端-分类管理 Service
 */
public interface CategoryService {

    /** 分类列表（全量，按排序值升序） */
    List<AdminCategoryVO> listAll();

    /** 新增分类 */
    AdminCategoryVO create(CreateCategoryRequest req);

    /** 编辑分类 */
    AdminCategoryVO update(UpdateCategoryRequest req);

    /** 切换显示/隐藏 */
    void toggleShow(Long categoryId, Integer isShow);

    /** 更新排序值 */
    void updateSortOrder(Long categoryId, Integer sortOrder);

    /** 检查是否可删除 */
    Map<String, Object> checkDeletable(Long categoryId);

    /** 删除分类 */
    void delete(Long categoryId);
}
