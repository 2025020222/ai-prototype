package com.linxian.service.impl;

import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.linxian.common.PageResult;
import com.linxian.dto.ShipOrderRequest;
import com.linxian.entity.OrderEntity;
import com.linxian.entity.OrderStatus;
import com.linxian.entity.UserEntity;
import com.linxian.mapper.OrderMapper;
import com.linxian.mapper.ProductMapper;
import com.linxian.mapper.UserMapper;
import com.linxian.service.AdminOrderService;
import com.linxian.vo.AdminOrderVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * B端-订单管理 Service 实现
 *
 * <h3>关键规则</h3>
 * <ul>
 *   <li>核销：仅 paid + pickup → completed（乐观锁防并发）</li>
 *   <li>发货：仅 paid + delivery → shipped（写入物流信息）</li>
 *   <li>退款审核：仅 refunding → refunded（同意）或 previousStatus（驳回）</li>
 *   <li>软删除：仅终结态（completed/cancelled/refunded）→ deleted=1</li>
 *   <li>操作人：暂写入固定 admin 用户 ID=1，PRD §5.10 实现后从 JWT 提取</li>
 * </ul>
 */
@Slf4j
@Service
public class AdminOrderServiceImpl implements AdminOrderService {

    private static final Long DEFAULT_OPERATOR_ID = 1L; // 暂固定，后续从JWT提取

    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;

    public AdminOrderServiceImpl(OrderMapper orderMapper, ProductMapper productMapper, UserMapper userMapper) {
        this.orderMapper = orderMapper;
        this.productMapper = productMapper;
        this.userMapper = userMapper;
    }

    // ======================== 列表查询 ========================

    @Override
    public PageResult<AdminOrderVO> listOrders(String keyword, String receiver, String status,
                                                String deliveryType, Integer deleted, int page, int size) {
        Page<AdminOrderVO> pageParam = new Page<>(page, size);
        com.baomidou.mybatisplus.core.metadata.IPage<AdminOrderVO> voPage = orderMapper.selectAdminOrderPage(pageParam, keyword, receiver, status, deliveryType, deleted);

        // 手机号脱敏
        if (voPage.getRecords() != null) {
            voPage.getRecords().forEach(this::maskPhone);
        }

        return PageResult.of(voPage);
    }

    // ======================== 详情查询 ========================

    @Override
    public AdminOrderVO getDetail(Long orderId) {
        AdminOrderVO vo = orderMapper.selectAdminOrderDetail(orderId);
        if (vo == null) {
            throw new IllegalArgumentException("订单不存在或已被删除");
        }
        maskPhone(vo);
        return vo;
    }

    // ======================== 自提核销 ========================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void verifyOrder(Long orderId, Long operatorId) {
        OrderEntity order = getOrderOrThrow(orderId);

        // 业务校验
        if (!OrderStatus.PAID.equals(order.getStatus())) {
            String msg = OrderStatus.COMPLETED.equals(order.getStatus()) || OrderStatus.CANCELLED.equals(order.getStatus())
                    ? "该订单已被核销或取消，请勿重复操作"
                    : "当前订单状态不支持核销";
            throw new IllegalArgumentException(msg);
        }
        if (!"pickup".equals(order.getDeliveryType())) {
            throw new IllegalArgumentException("仅自提订单支持核销");
        }

        // 乐观锁更新：WHERE id=? AND status='paid' AND update_time=?
        Long opId = operatorId != null ? operatorId : DEFAULT_OPERATOR_ID;
        LambdaUpdateWrapper<OrderEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(OrderEntity::getId, orderId)
               .eq(OrderEntity::getStatus, OrderStatus.PAID)
               .eq(OrderEntity::getUpdateTime, order.getUpdateTime())
               .set(OrderEntity::getStatus, OrderStatus.COMPLETED)
               .set(OrderEntity::getVerifierId, opId)
               .set(OrderEntity::getVerifyTime, LocalDateTime.now());

        int rows = orderMapper.update(null, wrapper);
        if (rows == 0) {
            throw new IllegalArgumentException("该订单已被核销，请勿重复操作");
        }

        log.info("核销成功: orderId={}, verifierId={}", orderId, opId);
    }

    // ======================== 标记发货 ========================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void shipOrder(ShipOrderRequest req, Long operatorId) {
        OrderEntity order = getOrderOrThrow(req.getOrderId());

        // 业务校验
        if (!OrderStatus.PAID.equals(order.getStatus())) {
            throw new IllegalArgumentException("当前订单状态不支持发货");
        }
        if (!"delivery".equals(order.getDeliveryType())) {
            throw new IllegalArgumentException("仅配送订单支持发货");
        }

        // 更新物流信息
        LambdaUpdateWrapper<OrderEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(OrderEntity::getId, req.getOrderId())
               .eq(OrderEntity::getStatus, OrderStatus.PAID)
               .eq(OrderEntity::getUpdateTime, order.getUpdateTime())
               .set(OrderEntity::getStatus, OrderStatus.SHIPPED)
               .set(OrderEntity::getLogisticsCompany, req.getLogisticsCompany())
               .set(OrderEntity::getLogisticsNo, req.getLogisticsNo())
               .set(OrderEntity::getShipTime, LocalDateTime.now());

        int rows = orderMapper.update(null, wrapper);
        if (rows == 0) {
            throw new IllegalArgumentException("该订单状态已变更，请刷新后重试");
        }

        log.info("发货成功: orderId={}, logistics={}, logisticsNo={}",
                req.getOrderId(), req.getLogisticsCompany(), req.getLogisticsNo());
    }

    // ======================== 同意退款 ========================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approveRefund(Long orderId, Long operatorId) {
        OrderEntity order = getOrderOrThrow(orderId);

        if (!OrderStatus.REFUNDING.equals(order.getStatus())) {
            throw new IllegalArgumentException("当前订单状态不支持退款审核");
        }

        // 原路退款
        if ("balance".equals(order.getPayMethod())) {
            UserEntity user = userMapper.selectById(order.getUserId());
            if (user != null) {
                user.setBalance(user.getBalance().add(order.getAmount()));
                userMapper.updateById(user);
                log.info("余额退回: userId={}, amount={}, newBalance={}",
                        user.getId(), order.getAmount(), user.getBalance());
            }
        }
        // wechat 支付在 MVP 阶段仅标记状态，不调用真实退款 API

        // 释放预扣库存（退款后商品恢复可售）
        int released = productMapper.releaseStock(order.getProductId(), order.getQuantity());
        if (released > 0) {
            log.info("退款释放库存: productId={}, qty={}", order.getProductId(), order.getQuantity());
        }

        Long opId = operatorId != null ? operatorId : DEFAULT_OPERATOR_ID;

        LambdaUpdateWrapper<OrderEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(OrderEntity::getId, orderId)
               .eq(OrderEntity::getStatus, OrderStatus.REFUNDING)
               .set(OrderEntity::getStatus, OrderStatus.REFUNDED)
               .set(OrderEntity::getRefundTime, LocalDateTime.now())
               .set(OrderEntity::getRefundOperatorId, opId);

        orderMapper.update(null, wrapper);

        log.info("退款成功: orderId={}, amount={}, operatorId={}", orderId, order.getAmount(), opId);
    }

    // ======================== 驳回退款 ========================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void rejectRefund(Long orderId, String reason, Long operatorId) {
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("驳回原因不能为空");
        }

        OrderEntity order = getOrderOrThrow(orderId);

        if (!OrderStatus.REFUNDING.equals(order.getStatus())) {
            throw new IllegalArgumentException("当前订单状态不支持退款审核");
        }

        String previousStatus = order.getPreviousStatus();
        if (previousStatus == null || previousStatus.isEmpty()) {
            // 防御性兜底：如果 previousStatus 未记录，回退到 paid
            previousStatus = OrderStatus.PAID;
            log.warn("订单 previousStatus 为空，兜底回退到 paid: orderId={}", orderId);
        }

        Long opId = operatorId != null ? operatorId : DEFAULT_OPERATOR_ID;

        LambdaUpdateWrapper<OrderEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(OrderEntity::getId, orderId)
               .eq(OrderEntity::getStatus, OrderStatus.REFUNDING)
               .set(OrderEntity::getStatus, previousStatus)
               .set(OrderEntity::getRefundRejectReason, reason.trim())
               .set(OrderEntity::getRefundTime, LocalDateTime.now())
               .set(OrderEntity::getRefundOperatorId, opId);

        orderMapper.update(null, wrapper);

        log.info("驳回退款: orderId={}, reason={}, revertedTo={}, operatorId={}",
                orderId, reason.trim(), previousStatus, opId);
    }

    // ======================== 软删除 ========================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void softDelete(Long orderId) {
        OrderEntity order = getOrderOrThrow(orderId);

        // 仅终结态可删除
        if (!OrderStatus.isTerminal(order.getStatus())) {
            throw new IllegalArgumentException("该订单尚未完结，无法删除");
        }

        if (order.getDeleted() != null && order.getDeleted() == 1) {
            throw new IllegalArgumentException("该订单已被删除");
        }

        LambdaUpdateWrapper<OrderEntity> wrapper = new LambdaUpdateWrapper<>();
        wrapper.eq(OrderEntity::getId, orderId)
               .set(OrderEntity::getDeleted, 1);

        orderMapper.update(null, wrapper);

        log.info("软删除订单: orderId={}, status={}", orderId, order.getStatus());
    }

    // ======================== 内部工具 ========================

    private OrderEntity getOrderOrThrow(Long orderId) {
        OrderEntity order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在或已被删除");
        }
        if (order.getDeleted() != null && order.getDeleted() == 1) {
            throw new IllegalArgumentException("订单已被删除");
        }
        return order;
    }

    /**
     * 手机号脱敏：13812340000 → 138****0000
     */
    private void maskPhone(AdminOrderVO vo) {
        if (vo != null && vo.getReceiverPhone() != null && vo.getReceiverPhone().length() >= 7) {
            String phone = vo.getReceiverPhone();
            vo.setReceiverPhone(phone.substring(0, 3) + "****" + phone.substring(phone.length() - 4));
        }
    }
}
