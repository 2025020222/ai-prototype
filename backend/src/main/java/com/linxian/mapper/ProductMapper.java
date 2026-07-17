package com.linxian.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.linxian.entity.ProductEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.apache.ibatis.annotations.Update;

@Mapper
public interface ProductMapper extends BaseMapper<ProductEntity> {

    /** 扣减库存（乐观锁：仅 stock >= qty 时扣减） */
    @Update("UPDATE t_product SET stock = stock - #{qty} WHERE id = #{productId} AND stock >= #{qty} AND status = 1")
    int deductStock(Long productId, int qty);

    /** 释放预扣库存（订单取消/超时时归还） */
    @Update("UPDATE t_product SET stock = stock + #{qty} WHERE id = #{productId}")
    int releaseStock(Long productId, int qty);

    /**
     * B端-商品分页列表（支持关键词搜索 + 分类筛选，按排序值+创建时间排序）
     */
    @Select("<script>" +
            "SELECT * FROM t_product WHERE 1=1" +
            "<if test='keyword != null and keyword != \"\"'> AND name LIKE CONCAT('%',#{keyword},'%')</if>" +
            "<if test='categoryId != null and categoryId > 0'> AND category_id = #{categoryId}</if>" +
            " ORDER BY sort_order ASC, create_time DESC" +
            "</script>")
    IPage<ProductEntity> selectAdminProductPage(Page<ProductEntity> page,
                                                 @Param("keyword") String keyword,
                                                 @Param("categoryId") Long categoryId);
}
