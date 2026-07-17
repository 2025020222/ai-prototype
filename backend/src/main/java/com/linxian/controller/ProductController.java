package com.linxian.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.linxian.common.Result;
import com.linxian.service.ProductService;
import com.linxian.util.JwtUtil;
import com.linxian.vo.ProductDetailVO;
import com.linxian.vo.ProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Tag(name = "C端-商品", description = "商品列表、详情与热榜")
@RestController
@RequestMapping("/product")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final JwtUtil jwtUtil;

    @Operation(summary = "获取商品列表（支持分类筛选和分页）")
    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @Parameter(description = "分类ID，0或不传表示全部") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "20") int size) {

        Page<ProductVO> result = productService.listProducts(categoryId, page, size);
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());
        return Result.ok(data, result.getTotal());
    }

    @Operation(summary = "获取热榜商品（按销量降序）")
    @GetMapping("/hot")
    public Result<Map<String, Object>> hot(
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "20") int size) {

        Page<ProductVO> result = productService.listHotProducts(page, size);
        Map<String, Object> data = new HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getCurrent());
        data.put("size", result.getSize());
        return Result.ok(data, result.getTotal());
    }

    @Operation(summary = "获取商品详情（支持可选登录态）")
    @GetMapping("/detail")
    public Result<ProductDetailVO> detail(
            @Parameter(description = "商品ID") @RequestParam Long id,
            HttpServletRequest request) {
        // 可选认证：手动解析token获取userId（不强制要求登录）
        Long userId = parseOptionalUserId(request);

        ProductDetailVO vo = productService.getProductDetail(id, userId);
        if (vo == null) {
            return Result.fail(404, "商品不存在");
        }
        return Result.ok(vo);
    }

    /** 尝试从Authorization header解析userId，失败返回null */
    private Long parseOptionalUserId(HttpServletRequest request) {
        String authHeader = request.getHeader("Authorization");
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return null;
        }
        try {
            String token = authHeader.substring(7);
            return jwtUtil.validateAndGetUserId(token);
        } catch (Exception e) {
            return null;
        }
    }
}
