package com.linxian.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.linxian.entity.CategoryEntity;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

@Mapper
public interface CategoryMapper extends BaseMapper<CategoryEntity> {

    /** 统计某分类下的商品数量 */
    @Select("SELECT COUNT(*) FROM t_product WHERE category_id = #{categoryId}")
    int countProductsByCategoryId(@Param("categoryId") Long categoryId);
}
