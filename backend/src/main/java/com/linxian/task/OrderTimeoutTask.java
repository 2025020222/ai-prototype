package com.linxian.task;

import com.linxian.service.OrderService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;

/**
 * 订单超时自动取消定时任务
 *
 * 每30秒扫描一次，取消已超过支付截止时间的待付款订单，释放预扣库存
 */
@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class OrderTimeoutTask {

    private final OrderService orderService;

    @PostConstruct
    public void init() {
        log.info("✅ 订单超时扫描任务已启动 — 每 30 秒检查一次超时 pending 订单");
    }

    /**
     * 每30秒执行一次
     */
    @Scheduled(fixedDelay = 30_000)
    public void cancelTimeoutOrders() {
        try {
            int count = orderService.cancelTimeoutOrders();
            if (count > 0) {
                log.info("定时任务-超时订单自动取消: {} 笔", count);
            }
        } catch (Exception e) {
            log.error("定时任务-超时订单取消失败: {}", e.getMessage(), e);
        }
    }
}
