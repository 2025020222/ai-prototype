package com.linxian.controller;

import com.linxian.common.Result;
import com.linxian.dto.CreateCategoryRequest;
import com.linxian.dto.UpdateCategoryRequest;
import com.linxian.service.CategoryService;
import com.linxian.vo.AdminCategoryVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.List;
import java.util.Map;

/**
 * B端-分类管理 Controller
 */
@Slf4j
@Tag(name = "B端-分类管理", description = "分类增删改查、显示开关、排序管理")
@RestController
@RequestMapping("/admin/category")
@RequiredArgsConstructor
public class AdminCategoryController {

    private final CategoryService categoryService;

    // ==================== 分类列表 ====================

    @Operation(summary = "分类列表（全量，按排序升序）")
    @GetMapping("/list")
    public Result<List<AdminCategoryVO>> list() {
        List<AdminCategoryVO> list = categoryService.listAll();
        return Result.ok(list, (long) list.size());
    }

    // ==================== 新增分类 ====================

    @Operation(summary = "新增分类")
    @PostMapping("/create")
    public Result<AdminCategoryVO> create(@Valid @RequestBody CreateCategoryRequest req) {
        AdminCategoryVO vo = categoryService.create(req);
        return Result.ok(vo, "分类添加成功");
    }

    // ==================== 编辑分类 ====================

    @Operation(summary = "编辑分类")
    @PutMapping("/update")
    public Result<AdminCategoryVO> update(@Valid @RequestBody UpdateCategoryRequest req) {
        AdminCategoryVO vo = categoryService.update(req);
        return Result.ok(vo, "分类修改成功");
    }

    // ==================== 切换显示 ====================

    @Operation(summary = "切换分类显示/隐藏")
    @PutMapping("/toggle-show")
    public Result<Void> toggleShow(
            @Parameter(description = "分类ID") @RequestParam Long categoryId,
            @Parameter(description = "目标状态：1显示 0隐藏") @RequestParam Integer isShow) {
        categoryService.toggleShow(categoryId, isShow);
        String msg = isShow == 1 ? "分类已显示" : "分类已隐藏";
        return Result.ok(null, msg);
    }

    // ==================== 更新排序 ====================

    @Operation(summary = "更新分类排序值")
    @PutMapping("/sort")
    public Result<Void> updateSort(
            @Parameter(description = "分类ID") @RequestParam Long categoryId,
            @Parameter(description = "排序值") @RequestParam Integer sortOrder) {
        categoryService.updateSortOrder(categoryId, sortOrder);
        return Result.ok(null, "排序已更新");
    }

    // ==================== 检查可删除性 ====================

    @Operation(summary = "检查分类是否可删除（是否有关联商品）")
    @GetMapping("/check-deletable")
    public Result<Map<String, Object>> checkDeletable(
            @Parameter(description = "分类ID") @RequestParam Long categoryId) {
        Map<String, Object> result = categoryService.checkDeletable(categoryId);
        return Result.ok(result);
    }

    // ==================== 删除分类 ====================

    @Operation(summary = "删除分类")
    @PostMapping("/delete")
    public Result<Void> delete(
            @Parameter(description = "分类ID") @RequestParam Long categoryId) {
        // 二次确认
        Map<String, Object> check = categoryService.checkDeletable(categoryId);
        if (Boolean.FALSE.equals(check.get("deletable"))) {
            return Result.fail(400, String.valueOf(check.get("reason")));
        }
        categoryService.delete(categoryId);
        return Result.ok(null, "分类已删除");
    }
}
