-- =============================================
-- V3 增量迁移脚本：收藏表 + 订单表
-- 在 init.sql 之后执行
-- =============================================

USE linxian;

-- -------------------------------------------------
-- t_favorite：用户收藏表
-- -------------------------------------------------
DROP TABLE IF EXISTS t_favorite;
CREATE TABLE t_favorite
(
    id          BIGINT   NOT NULL AUTO_INCREMENT COMMENT '主键',
    user_id     BIGINT   NOT NULL COMMENT '用户ID',
    product_id  BIGINT   NOT NULL COMMENT '商品ID',
    create_time DATETIME NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '收藏时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_user_product (user_id, product_id),
    KEY idx_user_id (user_id),
    KEY idx_product_id (product_id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='用户收藏表';

-- -------------------------------------------------
-- t_order：订单表
-- -------------------------------------------------
DROP TABLE IF EXISTS t_order;
CREATE TABLE t_order
(
    id             BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no       VARCHAR(32)    NOT NULL DEFAULT '' COMMENT '订单号（LX开头）',
    user_id        BIGINT         NOT NULL COMMENT '下单用户ID',
    product_id     BIGINT         NOT NULL COMMENT '商品ID',
    product_name   VARCHAR(128)   NOT NULL DEFAULT '' COMMENT '商品名称（冗余快照）',
    product_image  VARCHAR(255)   NOT NULL DEFAULT '' COMMENT '商品主图（冗余快照）',
    quantity       INT            NOT NULL DEFAULT 1 COMMENT '购买数量',
    amount         DECIMAL(12, 2) NOT NULL DEFAULT 0.00 COMMENT '订单金额',
    pay_method     VARCHAR(20)    NOT NULL DEFAULT 'wechat' COMMENT '支付方式：balance/wechat',
    status         VARCHAR(20)    NOT NULL DEFAULT 'paid' COMMENT '状态：paid/completed/cancelled',
    create_time    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time    DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user_id (user_id),
    KEY idx_product_id (product_id),
    KEY idx_status (status)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='订单表';

-- 给测试用户充点余额方便测试
UPDATE t_user SET balance = 500.00 WHERE account = '13800138000' AND balance < 500.00;
