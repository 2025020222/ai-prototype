-- =============================================
-- 数据库迁移：订单表结构升级（支持两阶段支付 + 15分钟超时）
-- v2.0 新增字段 / 索引
-- =============================================

USE linxian;

-- 新增订单相关字段
ALTER TABLE t_order
    ADD COLUMN delivery_type VARCHAR(16) NOT NULL DEFAULT 'delivery' COMMENT '配送方式：delivery(配送) / pickup(自提)' AFTER status,
    ADD COLUMN expire_time   DATETIME     DEFAULT NULL COMMENT '支付截止时间（创建时间+15分钟）' AFTER delivery_type,
    ADD COLUMN pay_time      DATETIME     DEFAULT NULL COMMENT '支付时间' AFTER expire_time,
    ADD COLUMN cancel_time   DATETIME     DEFAULT NULL COMMENT '取消时间' AFTER pay_time;

-- 添加索引（加速超时扫描和用户查询）
ALTER TABLE t_order
    ADD INDEX idx_user_status (user_id, status),
    ADD INDEX idx_status_expire (status, expire_time);
