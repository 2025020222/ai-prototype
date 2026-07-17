package com.linxian.controller;

import com.linxian.common.Result;
import com.linxian.service.FavoriteService;
import com.linxian.vo.FavoriteItemVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "C端-收藏", description = "商品收藏管理")
@RestController
@RequestMapping("/favorite")
@RequiredArgsConstructor
public class FavoriteController {

    private final FavoriteService favoriteService;

    @Operation(summary = "获取收藏列表")
    @GetMapping("/list")
    public Result<List<FavoriteItemVO>> list(HttpServletRequest request) {
        Long userId = (Long) request.getAttribute("userId");
        List<FavoriteItemVO> list = favoriteService.listFavorites(userId);
        return Result.ok(list);
    }

    @Operation(summary = "添加收藏")
    @PostMapping("/add")
    public Result<Void> add(HttpServletRequest request,
                            @RequestParam Long productId) {
        Long userId = (Long) request.getAttribute("userId");
        favoriteService.addFavorite(userId, productId);
        return Result.ok(null, "已加入收藏");
    }

    @Operation(summary = "取消收藏")
    @PostMapping("/remove")
    public Result<Void> remove(HttpServletRequest request,
                               @RequestParam Long productId) {
        Long userId = (Long) request.getAttribute("userId");
        favoriteService.removeFavorite(userId, productId);
        return Result.ok(null, "已取消收藏");
    }

    @Operation(summary = "检查是否已收藏")
    @GetMapping("/check")
    public Result<Map<String, Object>> check(HttpServletRequest request,
                                             @RequestParam Long productId) {
        Long userId = (Long) request.getAttribute("userId");
        boolean favorited = favoriteService.isFavorited(userId, productId);
        Map<String, Object> data = new HashMap<>();
        data.put("productId", productId);
        data.put("isFavorited", favorited);
        return Result.ok(data);
    }
}
