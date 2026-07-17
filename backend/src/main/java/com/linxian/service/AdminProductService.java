package com.linxian.service;

import com.linxian.common.PageResult;
import com.linxian.dto.CreateProductRequest;
import com.linxian.dto.UpdateProductRequest;
import com.linxian.vo.AdminProductVO;

import java.util.Map;

/**
 * B端-商品管理 Service
 */
public interface AdminProductService {

    /**
     * 分页查询商品列表（支持关键词 + 分类筛选）
     */
    PageResult<AdminProductVO> listProducts(String keyword, Long categoryId, int page, int size);

    /**
     * 新增商品
     */
    AdminProductVO create(CreateProductRequest req);

    /**
     * 编辑商品
     */
    AdminProductVO update(UpdateProductRequest req);

    /**
     * 上下架切换（status: 1上架 / 0下架）
     */
    void toggleStatus(Long productId, Integer status);

    /**
     * 更新排序值
     */
    void updateSortOrder(Long productId, Integer sortOrder);

    /**
     * 更新虚拟销量
     */
    void updateVirtualSales(Long productId, Integer virtualSales);

    /**
     * 删除商品
     */
    void delete(Long productId);

    /**
     * 检查商品是否可删除
     * @return {deletable: bool, reason: string}
     */
    Map<String, Object> checkDeletable(Long productId);
}
