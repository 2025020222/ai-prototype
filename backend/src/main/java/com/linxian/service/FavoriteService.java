package com.linxian.service;

import com.linxian.vo.FavoriteItemVO;

import java.util.List;

public interface FavoriteService {
    /** 添加收藏 */
    void addFavorite(Long userId, Long productId);
    /** 取消收藏 */
    void removeFavorite(Long userId, Long productId);
    /** 检查是否已收藏 */
    boolean isFavorited(Long userId, Long productId);
    /** 获取用户收藏列表 */
    List<FavoriteItemVO> listFavorites(Long userId);
}
