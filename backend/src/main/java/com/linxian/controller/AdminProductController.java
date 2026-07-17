package com.linxian.controller;

import com.linxian.common.PageResult;
import com.linxian.common.Result;
import com.linxian.dto.CreateProductRequest;
import com.linxian.dto.UpdateProductRequest;
import com.linxian.mapper.CategoryMapper;
import com.linxian.service.AdminProductService;
import com.linxian.vo.AdminProductVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * B端-商品管理 Controller
 * <p>
 * 提供商品增删改查、上下架、排序、虚拟销量等管理操作。
 * 本期暂不校验 admin 角色（完整登录在 PRD §5.10 实现），直接访问。
 */
@Slf4j
@Tag(name = "B端-商品管理", description = "商品增删改查、上下架、排序、虚拟销量管理")
@RestController
@RequestMapping("/admin/product")
@RequiredArgsConstructor
public class AdminProductController {

    private final AdminProductService adminProductService;
    private final CategoryMapper categoryMapper;

    // ==================== 分类下拉（辅助） ====================

    @Operation(summary = "获取分类选项（供新增/编辑表单下拉使用）")
    @GetMapping("/category-options")
    public Result<List<Map<String, Object>>> categoryOptions() {
        List<Map<String, Object>> options = categoryMapper.selectList(null).stream()
                .map(c -> {
                    Map<String, Object> m = new java.util.HashMap<>();
                    m.put("id", c.getId());
                    m.put("name", c.getName());
                    return m;
                })
                .collect(Collectors.toList());
        return Result.ok(options);
    }

    // ==================== 商品列表 ====================

    @Operation(summary = "商品列表（支持关键词搜索、分类筛选、分页）")
    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @Parameter(description = "商品名称关键词") @RequestParam(required = false) String keyword,
            @Parameter(description = "分类ID，0或不传表示全部") @RequestParam(required = false) Long categoryId,
            @Parameter(description = "页码") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页条数") @RequestParam(defaultValue = "20") int size) {

        PageResult<AdminProductVO> result = adminProductService.listProducts(keyword, categoryId, page, size);
        Map<String, Object> data = new java.util.HashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getPage());
        data.put("size", result.getSize());
        data.put("pages", result.getPages());
        return Result.ok(data, result.getTotal());
    }

    // ==================== 新增商品 ====================

    @Operation(summary = "新增商品")
    @PostMapping("/create")
    public Result<AdminProductVO> create(@Valid @RequestBody CreateProductRequest req) {
        AdminProductVO vo = adminProductService.create(req);
        return Result.ok(vo, "添加成功");
    }

    // ==================== 编辑商品 ====================

    @Operation(summary = "编辑商品")
    @PutMapping("/update")
    public Result<AdminProductVO> update(@Valid @RequestBody UpdateProductRequest req) {
        AdminProductVO vo = adminProductService.update(req);
        return Result.ok(vo, "修改成功");
    }

    // ==================== 上下架切换 ====================

    @Operation(summary = "上下架切换")
    @PutMapping("/toggle")
    public Result<Void> toggle(
            @Parameter(description = "商品ID") @RequestParam Long productId,
            @Parameter(description = "目标状态：1上架 0下架") @RequestParam Integer status) {
        adminProductService.toggleStatus(productId, status);
        String msg = status == 1 ? "已上架" : "已下架";
        return Result.ok(null, msg);
    }

    // ==================== 更新排序 ====================

    @Operation(summary = "更新排序值")
    @PutMapping("/sort")
    public Result<Void> updateSort(
            @Parameter(description = "商品ID") @RequestParam Long productId,
            @Parameter(description = "排序值") @RequestParam Integer sortOrder) {
        adminProductService.updateSortOrder(productId, sortOrder);
        return Result.ok(null, "排序已更新");
    }

    // ==================== 更新虚拟销量 ====================

    @Operation(summary = "更新虚拟销量")
    @PutMapping("/virtual-sales")
    public Result<Void> updateVirtualSales(
            @Parameter(description = "商品ID") @RequestParam Long productId,
            @Parameter(description = "虚拟销量") @RequestParam Integer virtualSales) {
        adminProductService.updateVirtualSales(productId, virtualSales);
        return Result.ok(null, "虚拟销量已更新");
    }

    // ==================== 检查可删除性 ====================

    @Operation(summary = "检查商品是否可删除（是否有未完成订单）")
    @GetMapping("/check-deletable")
    public Result<Map<String, Object>> checkDeletable(
            @Parameter(description = "商品ID") @RequestParam Long productId) {
        Map<String, Object> result = adminProductService.checkDeletable(productId);
        return Result.ok(result);
    }

    // ==================== 删除商品 ====================

    @Operation(summary = "删除商品")
    @PostMapping("/delete")
    public Result<Void> delete(
            @Parameter(description = "商品ID") @RequestParam Long productId) {
        // 二次确认：再次检查可删除性
        Map<String, Object> check = adminProductService.checkDeletable(productId);
        if (Boolean.FALSE.equals(check.get("deletable"))) {
            return Result.fail(400, String.valueOf(check.get("reason")));
        }
        adminProductService.delete(productId);
        return Result.ok(null, "已删除");
    }
}
