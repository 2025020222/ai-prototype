package com.linxian.controller;

import com.linxian.common.PageResult;
import com.linxian.common.Result;
import com.linxian.dto.ShipOrderRequest;
import com.linxian.service.AdminOrderService;
import com.linxian.vo.AdminOrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.*;

/**
 * B端-订单管理 Controller
 * <p>
 * 提供订单列表筛选、详情查看、自提核销、标记发货、退款审核、软删除。
 * 本期暂不校验 admin 角色（完整登录在 PRD §5.10 实现），直接访问。
 */
@Slf4j
@Tag(name = "B端-订单管理", description = "订单列表筛选、核销、发货、退款审核、软删除")
@RestController
@RequestMapping("/admin/order")
@RequiredArgsConstructor
public class AdminOrderController {

    private final AdminOrderService adminOrderService;

    // ==================== 订单列表 ====================

    @Operation(summary = "订单列表（支持关键词搜索、状态筛选、配送方式筛选、分页）")
    @GetMapping("/list")
    public Result<Map<String, Object>> list(
            @Parameter(description = "关键词（模糊匹配订单号/收货人）") @RequestParam(required = false) String keyword,
            @Parameter(description = "收货人姓名") @RequestParam(required = false) String receiver,
            @Parameter(description = "订单状态") @RequestParam(required = false) String status,
            @Parameter(description = "配送方式：delivery/pickup") @RequestParam(required = false) String deliveryType,
            @Parameter(description = "软删除筛选：0正常 1已删除") @RequestParam(required = false) Integer deleted,
            @Parameter(description = "页码（默认1）") @RequestParam(defaultValue = "1") int page,
            @Parameter(description = "每页条数（默认20）") @RequestParam(defaultValue = "20") int size) {

        PageResult<AdminOrderVO> result = adminOrderService.listOrders(
                keyword, receiver, status, deliveryType, deleted, page, size);

        Map<String, Object> data = new LinkedHashMap<>();
        data.put("records", result.getRecords());
        data.put("total", result.getTotal());
        data.put("current", result.getPage());
        data.put("size", result.getSize());
        data.put("pages", result.getPages());
        return Result.ok(data, result.getTotal());
    }

    // ==================== 订单详情 ====================

    @Operation(summary = "订单详情")
    @GetMapping("/detail")
    public Result<AdminOrderVO> detail(
            @Parameter(description = "订单ID", required = true) @RequestParam Long orderId) {
        AdminOrderVO vo = adminOrderService.getDetail(orderId);
        return Result.ok(vo);
    }

    // ==================== 自提核销 ====================

    @Operation(summary = "核销自提订单")
    @PostMapping("/verify")
    public Result<Void> verify(
            @Parameter(description = "订单ID", required = true) @RequestParam Long orderId) {
        adminOrderService.verifyOrder(orderId, null); // null→使用默认操作人ID
        return Result.ok(null, "核销成功");
    }

    // ==================== 标记发货 ====================

    @Operation(summary = "标记发货（填写物流信息）")
    @PutMapping("/ship")
    public Result<Void> ship(@Valid @RequestBody ShipOrderRequest req) {
        adminOrderService.shipOrder(req, null);
        return Result.ok(null, "发货成功");
    }

    // ==================== 同意退款 ====================

    @Operation(summary = "同意退款")
    @PostMapping("/refund/approve")
    public Result<Void> approveRefund(
            @Parameter(description = "订单ID", required = true) @RequestParam Long orderId) {
        adminOrderService.approveRefund(orderId, null);
        return Result.ok(null, "退款成功");
    }

    // ==================== 驳回退款 ====================

    @Operation(summary = "驳回退款（需填写驳回原因）")
    @PostMapping("/refund/reject")
    public Result<Void> rejectRefund(
            @Parameter(description = "订单ID", required = true) @RequestParam Long orderId,
            @Parameter(description = "驳回原因", required = true) @RequestParam String reason) {
        adminOrderService.rejectRefund(orderId, reason, null);
        return Result.ok(null, "已驳回退款");
    }

    // ==================== 软删除 ====================

    @Operation(summary = "软删除订单")
    @PutMapping("/delete")
    public Result<Void> delete(
            @Parameter(description = "订单ID", required = true) @RequestParam Long orderId) {
        adminOrderService.softDelete(orderId);
        return Result.ok(null, "已删除");
    }

    // ==================== 状态选项 ====================

    @Operation(summary = "获取订单状态选项（供前端Tab使用，含各状态数量）")
    @GetMapping("/status-options")
    public Result<List<Map<String, Object>>> statusOptions() {
        // 返回前端需要的状态列表
        List<Map<String, Object>> options = new ArrayList<>();

        options.add(statusItem("", "全部"));
        options.add(statusItem("pending", "待付款"));
        options.add(statusItem("paid-delivery", "待发货"));
        options.add(statusItem("paid-pickup", "待核销"));
        options.add(statusItem("shipped", "待收货"));
        options.add(statusItem("completed", "已完成"));
        options.add(statusItem("cancelled", "已取消"));
        options.add(statusItem("refunding", "退款中"));
        options.add(statusItem("refunded", "已退款"));
        options.add(statusItem("deleted", "已删除"));

        return Result.ok(options);
    }

    private Map<String, Object> statusItem(String key, String label) {
        Map<String, Object> m = new LinkedHashMap<>();
        m.put("key", key);
        m.put("label", label);
        return m;
    }
}
