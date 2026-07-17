package com.linxian.controller;

import com.linxian.common.PageResult;
import com.linxian.common.Result;
import com.linxian.dto.CreateOrderRequest;
import com.linxian.dto.PayOrderRequest;
import com.linxian.service.OrderService;
import com.linxian.vo.OrderVO;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

@Tag(name = "C端-订单", description = "订单创建、支付、取消、退款、查询")
@RestController
@RequestMapping("/order")
@RequiredArgsConstructor
public class OrderController {

    private final OrderService orderService;

    // ======================== 阶段一：创建订单 ========================

    @Operation(summary = "1. 创建订单（预扣库存，返回待付款订单）")
    @PostMapping("/create")
    public Result<OrderVO> create(HttpServletRequest request,
                                  @Validated @RequestBody CreateOrderRequest req) {
        Long userId = (Long) request.getAttribute("userId");
        OrderVO vo = orderService.createOrder(userId, req);
        return Result.ok(vo, "下单成功，请在15分钟内完成支付");
    }

    // ======================== 阶段二：支付订单 ========================

    @Operation(summary = "2. 支付订单（执行余额/微信支付）")
    @PostMapping("/{orderId}/pay")
    public Result<OrderVO> pay(HttpServletRequest request,
                               @PathVariable Long orderId,
                               @Validated @RequestBody PayOrderRequest req) {
        Long userId = (Long) request.getAttribute("userId");
        OrderVO vo = orderService.payOrder(userId, orderId, req.getPayMethod());
        return Result.ok(vo, "支付成功");
    }

    // ======================== 取消订单 ========================

    @Operation(summary = "取消订单（仅待付款状态可取消，释放库存）")
    @PostMapping("/{orderId}/cancel")
    public Result<OrderVO> cancel(HttpServletRequest request,
                                  @PathVariable Long orderId) {
        Long userId = (Long) request.getAttribute("userId");
        OrderVO vo = orderService.cancelOrder(userId, orderId);
        return Result.ok(vo, "订单已取消");
    }

    // ======================== 确认收货 ========================

    @Operation(summary = "确认收货（仅已发货状态可确认，变更为已完成）")
    @PostMapping("/{orderId}/confirm")
    public Result<OrderVO> confirm(HttpServletRequest request,
                                   @PathVariable Long orderId) {
        Long userId = (Long) request.getAttribute("userId");
        OrderVO vo = orderService.confirmReceive(userId, orderId);
        return Result.ok(vo, "确认收货成功");
    }

    // ======================== 发起退款申请 ========================

    @Operation(summary = "发起退款申请（仅 paid/shipped/completed 状态可发起，进入 refunding 等待审核）")
    @PostMapping("/{orderId}/refund")
    public Result<OrderVO> refund(HttpServletRequest request,
                                  @PathVariable Long orderId,
                                  @Parameter(description = "退款原因") @RequestParam String reason) {
        Long userId = (Long) request.getAttribute("userId");
        OrderVO vo = orderService.requestRefund(userId, orderId, reason);
        return Result.ok(vo, "退款申请已提交，请等待审核");
    }

    // ======================== 查询 ========================

    @Operation(summary = "订单列表（支持按状态筛选，多状态逗号分隔如 paid,shipped,completed）")
    @GetMapping("/list")
    public Result<PageResult<OrderVO>> list(HttpServletRequest request,
                                            @Parameter(description = "订单状态（逗号分隔多值）：pending/paid/shipped/completed/cancelled/refunding/refunded") @RequestParam(required = false) String status,
                                            @Parameter(description = "页码，默认1") @RequestParam(defaultValue = "1") int page,
                                            @Parameter(description = "每页条数，默认20") @RequestParam(defaultValue = "20") int size) {
        Long userId = (Long) request.getAttribute("userId");
        PageResult<OrderVO> pageResult = orderService.listOrders(userId, status, page, size);
        return Result.ok(pageResult, pageResult.getTotal());
    }

    @Operation(summary = "订单详情")
    @GetMapping("/{orderId}")
    public Result<OrderVO> detail(HttpServletRequest request,
                                  @PathVariable Long orderId) {
        Long userId = (Long) request.getAttribute("userId");
        OrderVO vo = orderService.getOrderDetail(userId, orderId);
        return Result.ok(vo);
    }
}
