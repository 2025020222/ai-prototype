package com.linxian.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.linxian.vo.ProductDetailVO;
import com.linxian.vo.ProductVO;

public interface ProductService {
    /**
     * 分页获取商品列表（可按分类筛选）
     * @param categoryId 分类ID，null或0表示全部
     */
    Page<ProductVO> listProducts(Long categoryId, int page, int size);

    /**
     * 获取热榜商品（按销量降序分页）
     */
    Page<ProductVO> listHotProducts(int page, int size);

    /**
     * 获取商品详情
     * @param productId 商品ID
     * @param userId 当前用户ID（可为null，表示未登录）
     */
    ProductDetailVO getProductDetail(Long productId, Long userId);
}
