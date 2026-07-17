package com.linxian.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.linxian.entity.FavoriteEntity;
import com.linxian.mapper.FavoriteMapper;
import com.linxian.service.FavoriteService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import com.linxian.vo.FavoriteItemVO;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;

import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class FavoriteServiceImpl implements FavoriteService {

    private final FavoriteMapper favoriteMapper;

    @Override
    public void addFavorite(Long userId, Long productId) {
        FavoriteEntity entity = new FavoriteEntity();
        entity.setUserId(userId);
        entity.setProductId(productId);
        try {
            favoriteMapper.insert(entity);
        } catch (DuplicateKeyException e) {
            // 已收藏，忽略
        }
    }

    @Override
    public void removeFavorite(Long userId, Long productId) {
        favoriteMapper.delete(new LambdaQueryWrapper<FavoriteEntity>()
                .eq(FavoriteEntity::getUserId, userId)
                .eq(FavoriteEntity::getProductId, productId));
    }

    @Override
    public boolean isFavorited(Long userId, Long productId) {
        return favoriteMapper.selectCount(new LambdaQueryWrapper<FavoriteEntity>()
                .eq(FavoriteEntity::getUserId, userId)
                .eq(FavoriteEntity::getProductId, productId)) > 0;
    }

    @Override
    public List<FavoriteItemVO> listFavorites(Long userId) {
        return favoriteMapper.selectFavoriteList(userId);
    }
}
