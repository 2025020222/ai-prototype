package com.linxian.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.linxian.entity.FavoriteEntity;
import com.linxian.vo.FavoriteItemVO;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface FavoriteMapper extends BaseMapper<FavoriteEntity> {

    /** 查询用户收藏列表（关联商品表） */
    @Select("SELECT f.id as favoriteId, f.product_id as productId, f.create_time as favoriteTime, "
            + "p.name as productName, p.price as productPrice, p.main_image as productImg, "
            + "p.stock as productStock, p.status as productStatus "
            + "FROM t_favorite f LEFT JOIN t_product p ON f.product_id = p.id "
            + "WHERE f.user_id = #{userId} ORDER BY f.create_time DESC")
    List<FavoriteItemVO> selectFavoriteList(Long userId);
}
