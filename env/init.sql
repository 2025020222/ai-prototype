-- =============================================
-- 邻鲜优选 — 数据库初始化脚本（完整版）
-- 数据库：linxian  | 字符集：utf8mb4
-- 说明：DROP TABLE IF EXISTS 幂等安全，可重复执行
-- =============================================

USE linxian;

-- =============================================
-- 1. t_demo — 连通性验证表
-- =============================================
DROP TABLE IF EXISTS t_demo;
CREATE TABLE t_demo
(
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    name        VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '名称',
    description VARCHAR(255) NOT NULL DEFAULT '' COMMENT '描述',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='连通性验证Demo表';

INSERT INTO t_demo (name, description) VALUES
    ('邻鲜优选', '前端→后端→数据库全链路连通验证成功！'),
    ('MySQL 8.0', '关系数据库连接正常'),
    ('Spring Boot 2.7', '后端服务启动正常'),
    ('Vue 3 前端', '前后端分离架构验证通过');

-- =============================================
-- 2. t_user — 用户表（C端消费者 + B端管理员/核销员）
-- =============================================
DROP TABLE IF EXISTS t_user;
CREATE TABLE t_user
(
    id                 BIGINT         NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    account            VARCHAR(32)    NOT NULL DEFAULT '' COMMENT '登录账号（手机号）',
    password           VARCHAR(128)   NOT NULL DEFAULT '' COMMENT '密码（BCrypt加密）',
    nickname           VARCHAR(64)    NOT NULL DEFAULT '' COMMENT '昵称',
    avatar             VARCHAR(255)   NOT NULL DEFAULT '' COMMENT '头像URL',
    gender             TINYINT        NOT NULL DEFAULT 0 COMMENT '性别：0未知 1男 2女',
    real_name          VARCHAR(32)    NOT NULL DEFAULT '' COMMENT '真实姓名',
    phone              VARCHAR(32)    NOT NULL DEFAULT '' COMMENT '手机号',
    balance            DECIMAL(12,2)  NOT NULL DEFAULT 0.00 COMMENT '账户余额',
    role               VARCHAR(20)    NOT NULL DEFAULT 'CONSUMER' COMMENT '角色：CONSUMER/ADMIN/VERIFIER',
    status             TINYINT        NOT NULL DEFAULT 1 COMMENT '状态：1正常 0禁用',
    last_login_at      DATETIME       DEFAULT NULL COMMENT '最后登录时间',
    login_ip           VARCHAR(64)    NOT NULL DEFAULT '' COMMENT '最后登录IP',
    login_fail_count   INT            NOT NULL DEFAULT 0 COMMENT '登录失败计数，成功后归零',
    locked_until       DATETIME       DEFAULT NULL COMMENT '锁定截止时间，NULL表示未锁定',
    password_updated_at DATETIME      DEFAULT NULL COMMENT '密码最近修改时间',
    create_time        DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time        DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_account (account)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='用户表';

-- 预设管理员账号：admin / admin123
INSERT INTO t_user (account, password, nickname, role, status, create_time)
VALUES ('admin', '$2a$10$P0gPfnkeCfi0N6fcEfZbGOgetU86THFoo9M29v7.SvaiDZ/mQMAO.', '陈姐', 'ADMIN', 1, NOW())
ON DUPLICATE KEY UPDATE role = 'ADMIN';

-- =============================================
-- 3. t_banner — 首页轮播图
-- =============================================
DROP TABLE IF EXISTS t_banner;
CREATE TABLE t_banner
(
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    image_url   VARCHAR(500) NOT NULL DEFAULT '' COMMENT '图片URL',
    link_url    VARCHAR(500) NOT NULL DEFAULT '' COMMENT '跳转链接（空则不跳转）',
    sort_order  INT          NOT NULL DEFAULT 0 COMMENT '排序值（越小越靠前）',
    is_show     TINYINT      NOT NULL DEFAULT 1 COMMENT '是否显示：1是 0否',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='首页轮播图';

INSERT INTO t_banner (image_url, sort_order, is_show) VALUES
('https://images.unsplash.com/photo-1610832958506-aa56368176cf?w=400&h=170&fit=crop&q=80', 1, 1),
('https://images.unsplash.com/photo-1579613832125-5d34a13ffe2a?w=400&h=170&fit=crop&q=80', 2, 1),
('https://images.unsplash.com/photo-1607623814075-e51df1bdc82f?w=400&h=170&fit=crop&q=80', 3, 1),
('https://images.unsplash.com/photo-1610348725531-843dff563e2c?w=400&h=170&fit=crop&q=80', 4, 1);

-- =============================================
-- 4. t_category — 商品分类
-- =============================================
DROP TABLE IF EXISTS t_category;
CREATE TABLE t_category
(
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    name        VARCHAR(32)  NOT NULL DEFAULT '' COMMENT '分类名称',
    icon        VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '图标（emoji或URL）',
    description VARCHAR(255) DEFAULT '' COMMENT '分类描述',
    sort_order  INT          NOT NULL DEFAULT 0 COMMENT '排序值',
    is_show     TINYINT      NOT NULL DEFAULT 1 COMMENT '是否显示：1是 0否',
    create_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME     NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='商品分类';

INSERT INTO t_category (name, icon, sort_order, is_show) VALUES
('水果生鲜', '🍎', 1, 1),
('食品粮油', '🌾', 2, 1),
('特卖促销', '🔥', 3, 1),
('进口水果', '🍇', 4, 1);

-- =============================================
-- 5. t_product — 商品表
-- =============================================
DROP TABLE IF EXISTS t_product;
CREATE TABLE t_product
(
    id            BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    name          VARCHAR(128)   NOT NULL DEFAULT '' COMMENT '商品名称',
    price         DECIMAL(10,2)  NOT NULL DEFAULT 0.00 COMMENT '价格',
    description   VARCHAR(255)   NOT NULL DEFAULT '' COMMENT '商品描述',
    stock         INT            NOT NULL DEFAULT 0 COMMENT '库存',
    warning       INT            NOT NULL DEFAULT 0 COMMENT '库存预警阈值',
    weight        DECIMAL(10,2)  NOT NULL DEFAULT 0.00 COMMENT '商品重量',
    unit          VARCHAR(16)    NOT NULL DEFAULT 'kg' COMMENT '单位(kg/g/斤)',
    sales         INT            NOT NULL DEFAULT 0 COMMENT '销量',
    virtual_sales INT            NOT NULL DEFAULT 0 COMMENT '虚拟销量（运营可配）',
    main_image    VARCHAR(500)   NOT NULL DEFAULT '' COMMENT '主图URL',
    images        TEXT           COMMENT '商品图片列表（JSON数组）',
    detail        TEXT           COMMENT '商品详情（富文本）',
    sub_detail    VARCHAR(500)   NOT NULL DEFAULT '' COMMENT '商品详情副文本（C端可见）',
    remark        VARCHAR(500)   DEFAULT '' COMMENT '商家备注（仅管理员可见）',
    category_id   BIGINT         DEFAULT NULL COMMENT '所属分类ID（NULL表示全品类）',
    sort_order    INT            NOT NULL DEFAULT 0 COMMENT '排序值（越小越靠前）',
    status        TINYINT        NOT NULL DEFAULT 1 COMMENT '状态：1上架 0下架',
    create_time   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time   DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    INDEX idx_category_id (category_id),
    INDEX idx_sales (sales),
    INDEX idx_sort_order (sort_order)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='商品表';

INSERT INTO t_product (name, price, description, stock, sales, main_image, category_id, sort_order, status) VALUES
('新疆阿克苏冰糖心苹果', 29.90, '脆甜多汁·产地直发', 120, 1560, 'https://images.unsplash.com/photo-1560806887-1e4cd0b6cbd6?w=400&fit=crop&q=80', 1, 1, 1),
('泰国金枕头榴莲 2-3斤装', 89.00, '软糯香甜·果肉金黄', 35, 980, 'https://images.unsplash.com/photo-1587132137056-bf081016ea6e?w=400&fit=crop&q=80', 4, 2, 1),
('海南小台农芒果 5斤装', 19.90, '果香浓郁·细腻无丝', 200, 2340, 'https://images.unsplash.com/photo-1553279768-865429fa0078?w=400&fit=crop&q=80', 1, 3, 1),
('智利车厘子 JJ级 2斤装', 69.90, '颗颗饱满·甜蜜爆汁', 0, 3200, 'https://images.unsplash.com/photo-1524504388940-b1c1722653e1?w=400&fit=crop&q=80', 4, 4, 1),
('东北五常大米 5kg装', 49.90, '稻花香2号·软糯弹牙', 500, 890, 'https://images.unsplash.com/photo-1586201375761-83865001e31c?w=400&fit=crop&q=80', 2, 5, 1),
('山东大樱桃 3斤装', 39.90, '露天种植·酸甜可口', 80, 1890, 'https://images.unsplash.com/photo-1559181567-c3190ca9959b?w=400&fit=crop&q=80', 1, 6, 1),
('越南红心火龙果 5斤', 25.90, '甜蜜多汁·果肉细腻', 150, 1230, 'https://images.unsplash.com/photo-1527325678964-54921661f888?w=400&fit=crop&q=80', 4, 7, 1),
('金龙鱼花生油 5L', 89.90, '一级压榨·浓香纯正', 200, 670, 'https://images.unsplash.com/photo-1474979266404-7eaacbcd87c5?w=400&fit=crop&q=80', 2, 8, 1),
('赣南脐橙 10斤装', 35.90, '皮薄汁多·维C满满', 300, 2780, 'https://images.unsplash.com/photo-1547514701-42782101795e?w=400&fit=crop&q=80', 1, 9, 1),
('澳洲进口牛排 200g×5', 128.00, '谷饲安格斯·鲜嫩多汁', 40, 560, 'https://images.unsplash.com/photo-1600891964092-4316c288032e?w=400&fit=crop&q=80', 4, 10, 1),
('陕西洛川红富士 10斤', 45.90, '高山种植·脆甜爽口', 180, 1450, 'https://images.unsplash.com/photo-1570913149827-d2ac84ab3f7a?w=400&fit=crop&q=80', 1, 11, 1),
('限时特卖-进口蓝莓4盒装', 49.90, '超大果径·纯净无添加', 25, 4500, 'https://images.unsplash.com/photo-1498557850523-fd3d118b962e?w=400&fit=crop&q=80', 3, 12, 1);

-- 给测试用户充点余额方便测试
UPDATE t_user SET balance = 500.00 WHERE account = '13800138000' AND balance < 500.00;

-- =============================================
-- 6. t_favorite — 用户收藏表
-- =============================================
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

-- =============================================
-- 7. t_order — 订单表
-- =============================================
DROP TABLE IF EXISTS t_order;
CREATE TABLE t_order
(
    id                   BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键',
    order_no             VARCHAR(32)    NOT NULL DEFAULT '' COMMENT '订单号（LX开头）',
    user_id              BIGINT         NOT NULL COMMENT '下单用户ID',
    receiver_name        VARCHAR(32)    NOT NULL DEFAULT '' COMMENT '收货人姓名',
    receiver_phone       VARCHAR(32)    NOT NULL DEFAULT '' COMMENT '收货人手机号',
    address              VARCHAR(255)   NOT NULL DEFAULT '' COMMENT '收货地址',
    pickup_store         VARCHAR(128)   NOT NULL DEFAULT '' COMMENT '取货门店（自提场景）',
    product_id           BIGINT         NOT NULL COMMENT '商品ID',
    product_name         VARCHAR(128)   NOT NULL DEFAULT '' COMMENT '商品名称（冗余快照）',
    product_image        VARCHAR(255)   NOT NULL DEFAULT '' COMMENT '商品主图（冗余快照）',
    quantity             INT            NOT NULL DEFAULT 1 COMMENT '购买数量',
    amount               DECIMAL(12,2)  NOT NULL DEFAULT 0.00 COMMENT '订单金额',
    pay_method           VARCHAR(20)    NOT NULL DEFAULT 'wechat' COMMENT '支付方式：balance/wechat',
    status               VARCHAR(20)    NOT NULL DEFAULT 'paid' COMMENT '状态',
    delivery_type        VARCHAR(16)    NOT NULL DEFAULT 'delivery' COMMENT '配送方式：delivery/pickup',
    logistics_no         VARCHAR(64)    NOT NULL DEFAULT '' COMMENT '物流单号',
    logistics_company    VARCHAR(64)    NOT NULL DEFAULT '' COMMENT '物流公司',
    ship_time            DATETIME       DEFAULT NULL COMMENT '发货时间',
    verifier_id          BIGINT         DEFAULT NULL COMMENT '核销人ID',
    verify_time          DATETIME       DEFAULT NULL COMMENT '核销时间',
    refund_reason        VARCHAR(255)   NOT NULL DEFAULT '' COMMENT '退款原因（用户填写）',
    refund_reject_reason VARCHAR(255)   NOT NULL DEFAULT '' COMMENT '驳回退款原因（管理员填写）',
    refund_time          DATETIME       DEFAULT NULL COMMENT '退款处理时间',
    refund_operator_id   BIGINT         DEFAULT NULL COMMENT '退款审核人ID',
    previous_status      VARCHAR(20)    NOT NULL DEFAULT '' COMMENT '退款前状态（驳回时恢复）',
    deleted              TINYINT        NOT NULL DEFAULT 0 COMMENT '软删除：0正常 1已删除',
    expire_time          DATETIME       DEFAULT NULL COMMENT '支付截止时间',
    pay_time             DATETIME       DEFAULT NULL COMMENT '支付时间',
    cancel_time          DATETIME       DEFAULT NULL COMMENT '取消时间',
    create_time          DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time          DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_order_no (order_no),
    KEY idx_user_id (user_id),
    KEY idx_product_id (product_id),
    KEY idx_status (status),
    KEY idx_user_status (user_id, status),
    KEY idx_status_expire (status, expire_time),
    KEY idx_deleted_status (deleted, status),
    KEY idx_receiver_name (receiver_name)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='订单表';
