package com.linxian.service.impl;

import cn.hutool.core.util.IdUtil;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.linxian.common.PageResult;
import com.linxian.dto.CreateOrderRequest;
import com.linxian.entity.OrderEntity;
import com.linxian.entity.OrderStatus;
import com.linxian.entity.ProductEntity;
import com.linxian.entity.UserEntity;
import com.linxian.mapper.OrderMapper;
import com.linxian.mapper.ProductMapper;
import com.linxian.mapper.UserMapper;
import com.linxian.service.OrderService;
import com.linxian.vo.OrderVO;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.PostConstruct;
import java.math.BigDecimal;
import java.time.Duration;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Arrays;
import java.util.List;

/**
 * 订单服务实现 — 两阶段下单支付
 *
 * <h3>核心流程</h3>
 * <pre>
 * 阶段一：createOrder
 *   校验商品 → 预扣库存 → 创建 pending 订单 → Redis 15分钟超时 Key
 *
 * 阶段二：payOrder
 *   校验订单状态(仅 pending) → 余额扣减/微信支付 → 更新订单状态 → 删除 Redis 超时 Key
 *
 * 超时回滚：定时任务扫描
 *   pending + expireTime <= now → cancelled → 释放库存 → 删除 Redis Key
 * </pre>
 */
@Slf4j
@Service
public class OrderServiceImpl implements OrderService {

    private final OrderMapper orderMapper;
    private final ProductMapper productMapper;
    private final UserMapper userMapper;
    /** Redis 可选依赖：无 Redis 可用时，超时机制降级为仅 DB 定时任务兜底 */
    @Autowired(required = false)
    private StringRedisTemplate stringRedisTemplate;

    public OrderServiceImpl(OrderMapper orderMapper, ProductMapper productMapper, UserMapper userMapper) {
        this.orderMapper = orderMapper;
        this.productMapper = productMapper;
        this.userMapper = userMapper;
    }

    /** 支付超时时间（分钟） */
    private static final Duration PAY_TIMEOUT = Duration.ofMinutes(15);
    /** Redis 超时 Key 前缀 */
    private static final String TIMEOUT_KEY_PREFIX = "order:timeout:";

    /** 安全设置 Redis 超时 Key（无 Redis 时静默忽略） */
    private void setRedisTimeoutKey(Long orderId) {
        if (stringRedisTemplate == null) return;
        try {
            stringRedisTemplate.opsForValue().set(TIMEOUT_KEY_PREFIX + orderId, OrderStatus.PENDING, PAY_TIMEOUT);
        } catch (Exception e) {
            log.warn("Redis 操作失败(set timeout key): orderId={}, error={}", orderId, e.getMessage());
        }
    }

    /** 安全删除 Redis Key（无 Redis 时静默忽略） */
    private void deleteRedisKeyIfPresent(Long orderId) {
        if (stringRedisTemplate == null) return;
        try {
            stringRedisTemplate.delete(TIMEOUT_KEY_PREFIX + orderId);
        } catch (Exception e) {
            log.warn("Redis 操作失败(delete key): orderId={}, error={}", orderId, e.getMessage());
        }
    }

    /**
     * 启动时诊断 Redis 可用性并输出清晰的状态日志
     */
    @PostConstruct
    public void initRedisDiagnostic() {
        if (stringRedisTemplate == null) {
            log.warn("══════════════════════════════════════════════");
            log.warn("  ⚠ Redis 未连接 - 超时机制降级模式");
            log.warn("  订单超时回调依赖 DB 定时扫描（每 30 秒）");
            log.warn("  支付窗口仍为 15 分钟，延迟最多 30 秒");
            log.warn("  生产环境请部署 Redis 以获得实时超时回调");
            log.warn("══════════════════════════════════════════════");
            return;
        }
        try {
            stringRedisTemplate.opsForValue().get("health:check");
            log.info("✅ Redis 已连接 — 订单超时将通过 Key 过期事件实时回调");
        } catch (Exception e) {
            log.warn("⚠ Redis 连接失败({}) — 降级为 DB 定时扫描模式", e.getMessage());
        }
    }

    // ======================== 阶段一：创建待付款订单 ========================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO createOrder(Long userId, CreateOrderRequest req) {
        // 1. 查询商品
        ProductEntity product = productMapper.selectById(req.getProductId());
        if (product == null || product.getStatus() != 1) {
            throw new IllegalArgumentException("商品不存在或已下架");
        }

        // 2. 计算数量与金额（金额以后端为准，防止前端篡改）
        int qty = req.getQuantity() != null && req.getQuantity() > 0 ? req.getQuantity() : 1;
        BigDecimal amount = product.getPrice().multiply(BigDecimal.valueOf(qty));

        // 3. 乐观锁预扣库存
        if (product.getStock() < qty) {
            throw new IllegalArgumentException("商品库存不足，下单失败");
        }
        int updated = productMapper.deductStock(product.getId(), qty);
        if (updated <= 0) {
            throw new IllegalArgumentException("商品库存不足，下单失败");
        }

        // 4. 生成订单号
        String orderNo = "LX" + LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMddHHmmss"))
                + IdUtil.fastSimpleUUID().substring(0, 6).toUpperCase();

        LocalDateTime now = LocalDateTime.now();
        String deliveryType = req.getDeliveryType() != null ? req.getDeliveryType() : "delivery";

        // 5. 创建待付款订单
        OrderEntity order = new OrderEntity();
        order.setOrderNo(orderNo);
        order.setUserId(userId);
        order.setProductId(product.getId());
        order.setProductName(product.getName());
        order.setProductImage(product.getMainImage());
        order.setQuantity(qty);
        order.setAmount(amount);
        order.setStatus(OrderStatus.PENDING);
        order.setDeliveryType(deliveryType);
        order.setDeleted(0);
        // 支付方式暂不设，待付款时确定
        order.setExpireTime(now.plus(PAY_TIMEOUT));
        orderMapper.insert(order);

        // 6. 设置 Redis 15分钟超时 Key（无 Redis 时降级为仅 DB 定时扫描）
        setRedisTimeoutKey(order.getId());

        log.info("订单创建成功: orderId={}, orderNo={}, amount={}, expireTime={}",
                order.getId(), orderNo, amount, order.getExpireTime());

        return toVO(order);
    }

    // ======================== 阶段二：执行支付 ========================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO payOrder(Long userId, Long orderId, String payMethod) {
        // 1. 查询订单
        OrderEntity order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权操作此订单");
        }

        // 2. 校验订单状态
        if (!OrderStatus.PENDING.equals(order.getStatus())) {
            throw new IllegalArgumentException("订单状态异常，无法支付");
        }
        if (order.getExpireTime() != null && order.getExpireTime().isBefore(LocalDateTime.now())) {
            // 订单已超时，直接取消
            cancelOrderInternal(order);
            throw new IllegalArgumentException("订单已超时，请重新下单");
        }

        // 3. 根据支付方式处理
        if ("balance".equals(payMethod)) {
            return payByBalance(userId, order);
        } else if ("wechat".equals(payMethod)) {
            return payByWechat(userId, order);
        } else {
            throw new IllegalArgumentException("不支持的支付方式：" + payMethod);
        }
    }

    /**
     * 余额支付
     */
    private OrderVO payByBalance(Long userId, OrderEntity order) {
        // 1. 查询用户并校验余额
        UserEntity user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (user.getBalance().compareTo(order.getAmount()) < 0) {
            throw new IllegalArgumentException("账户余额不足，请选择其他支付方式");
        }

        // 2. 扣减余额
        user.setBalance(user.getBalance().subtract(order.getAmount()));
        userMapper.updateById(user);

        // 3. 更新订单状态
        order.setPayMethod("balance");
        order.setStatus(OrderStatus.PAID);
        order.setPayTime(LocalDateTime.now());
        orderMapper.updateById(order);

        // 4. 删除 Redis 超时 Key
        deleteRedisKeyIfPresent(order.getId());

        // 5. 更新商品销量
        ProductEntity product = productMapper.selectById(order.getProductId());
        if (product != null) {
            product.setSales((product.getSales() != null ? product.getSales() : 0) + order.getQuantity());
            productMapper.updateById(product);
        }

        log.info("余额支付成功: orderId={}, orderNo={}, amount={}, balanceRemain={}",
                order.getId(), order.getOrderNo(), order.getAmount(), user.getBalance());

        return toVO(order);
    }

    /**
     * 微信支付（MVP阶段为模拟支付）
     */
    private OrderVO payByWechat(Long userId, OrderEntity order) {
        // MVP阶段：微信支付直接模拟成功
        order.setPayMethod("wechat");
        order.setStatus(OrderStatus.PAID);
        order.setPayTime(LocalDateTime.now());
        orderMapper.updateById(order);

        // 删除 Redis 超时 Key
        deleteRedisKeyIfPresent(order.getId());

        // 更新商品销量
        ProductEntity product = productMapper.selectById(order.getProductId());
        if (product != null) {
            product.setSales((product.getSales() != null ? product.getSales() : 0) + order.getQuantity());
            productMapper.updateById(product);
        }

        log.info("微信支付成功(模拟): orderId={}, orderNo={}, amount={}",
                order.getId(), order.getOrderNo(), order.getAmount());

        return toVO(order);
    }

    // ======================== 取消订单 ========================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO cancelOrder(Long userId, Long orderId) {
        OrderEntity order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权操作此订单");
        }
        if (!OrderStatus.PENDING.equals(order.getStatus())) {
            throw new IllegalArgumentException("当前订单状态不可取消");
        }

        cancelOrderInternal(order);
        return toVO(order);
    }

    /**
     * 内部取消逻辑（释放库存 + 更新状态 + 删除Redis Key）
     */
    private void cancelOrderInternal(OrderEntity order) {
        // 1. 更新订单状态
        order.setStatus(OrderStatus.CANCELLED);
        order.setCancelTime(LocalDateTime.now());
        orderMapper.updateById(order);

        // 2. 释放预扣库存
        productMapper.releaseStock(order.getProductId(), order.getQuantity());

        // 3. 删除 Redis 超时 Key
        deleteRedisKeyIfPresent(order.getId());

        log.info("订单已取消: orderId={}, orderNo={}, reason={}",
                order.getId(), order.getOrderNo(),
                order.getCancelTime() != null ? "超时自动取消" : "用户主动取消");
    }

    // ======================== 确认收货 ========================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO confirmReceive(Long userId, Long orderId) {
        OrderEntity order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权操作此订单");
        }
        if (!OrderStatus.SHIPPED.equals(order.getStatus())) {
            throw new IllegalArgumentException("当前订单状态不支持确认收货");
        }

        order.setStatus(OrderStatus.COMPLETED);
        orderMapper.updateById(order);

        log.info("确认收货成功: orderId={}, orderNo={}", order.getId(), order.getOrderNo());
        return toVO(order);
    }

    // ======================== 发起退款申请 ========================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public OrderVO requestRefund(Long userId, Long orderId, String reason) {
        if (reason == null || reason.trim().isEmpty()) {
            throw new IllegalArgumentException("退款原因不能为空");
        }

        OrderEntity order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权操作此订单");
        }

        // 仅已支付、已发货、已完成状态可发起退款
        String currentStatus = order.getStatus();
        if (!OrderStatus.PAID.equals(currentStatus)
                && !OrderStatus.SHIPPED.equals(currentStatus)
                && !OrderStatus.COMPLETED.equals(currentStatus)) {
            throw new IllegalArgumentException("当前订单状态不支持退款申请");
        }

        // 保存退款前状态，进入退款中
        order.setPreviousStatus(currentStatus);
        order.setStatus(OrderStatus.REFUNDING);
        order.setRefundReason(reason.trim());
        orderMapper.updateById(order);

        log.info("退款申请已发起: orderId={}, orderNo={}, reason={}, previousStatus={}",
                order.getId(), order.getOrderNo(), reason.trim(), currentStatus);

        return toVO(order);
    }

    // ======================== 查询 ========================

    @Override
    public PageResult<OrderVO> listOrders(Long userId, String status, int page, int size) {
        // 支持逗号分隔的多状态查询，如 "paid,shipped,completed"
        List<String> statusList = null;
        if (status != null && !status.isEmpty()) {
            statusList = Arrays.asList(status.split(","));
        }
        Page<OrderEntity> pageParam = new Page<>(page, size);
        IPage<OrderEntity> entityPage = orderMapper.selectUserOrders(pageParam, userId, statusList);
        return PageResult.of(entityPage, this::toVO);
    }

    @Override
    public OrderVO getOrderDetail(Long userId, Long orderId) {
        OrderEntity order = orderMapper.selectById(orderId);
        if (order == null) {
            throw new IllegalArgumentException("订单不存在");
        }
        if (!order.getUserId().equals(userId)) {
            throw new IllegalArgumentException("无权查看此订单");
        }
        return toVO(order);
    }

    // ======================== 定时任务：超时取消 ========================

    @Override
    @Transactional(rollbackFor = Exception.class)
    public int cancelTimeoutOrders() {
        // 1. 查询已超时的待支付订单（获取完整信息用于释放库存）
        java.util.List<OrderEntity> expiredOrders = orderMapper.selectExpiredOrders();
        if (expiredOrders.isEmpty()) {
            return 0;
        }

        // 2. 批量取消（一次 UPDATE 批量完成）
        int count = orderMapper.cancelExpiredOrders();

        // 3. 释放库存 + 清理 Redis Key
        for (OrderEntity order : expiredOrders) {
            productMapper.releaseStock(order.getProductId(), order.getQuantity());
            deleteRedisKeyIfPresent(order.getId());
        }

        log.info("超时订单处理完成: 共取消 {} 笔订单", count);
        return count;
    }

    // ======================== VO 转换 ========================

    private OrderVO toVO(OrderEntity e) {
        return OrderVO.builder()
                .id(e.getId())
                .orderNo(e.getOrderNo())
                .userId(e.getUserId())
                .productId(e.getProductId())
                .productName(e.getProductName())
                .productImage(e.getProductImage())
                .quantity(e.getQuantity())
                .amount(e.getAmount())
                .payMethod(e.getPayMethod())
                .status(e.getStatus())
                .deliveryType(e.getDeliveryType())
                // v7 新增字段
                .receiverName(e.getReceiverName())
                .receiverPhone(e.getReceiverPhone())
                .address(e.getAddress())
                .pickupStore(e.getPickupStore())
                .logisticsNo(e.getLogisticsNo())
                .logisticsCompany(e.getLogisticsCompany())
                .shipTime(e.getShipTime())
                .verifyTime(e.getVerifyTime())
                .refundReason(e.getRefundReason())
                .refundRejectReason(e.getRefundRejectReason())
                .refundTime(e.getRefundTime())
                // 原有时间字段
                .expireTime(e.getExpireTime())
                .payTime(e.getPayTime())
                .cancelTime(e.getCancelTime())
                .createTime(e.getCreateTime())
                .updateTime(e.getUpdateTime())
                .build();
    }
}
