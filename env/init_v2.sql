-- =============================================
-- v2 业务表：Banner / 分类 / 商品
-- =============================================
USE linxian;

-- -------------------------------------------------
-- t_banner：首页轮播图
-- -------------------------------------------------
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

-- -------------------------------------------------
-- t_category：商品分类
-- -------------------------------------------------
DROP TABLE IF EXISTS t_category;
CREATE TABLE t_category
(
    id          BIGINT       NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    name        VARCHAR(32)  NOT NULL DEFAULT '' COMMENT '分类名称',
    icon        VARCHAR(64)  NOT NULL DEFAULT '' COMMENT '图标（emoji或URL）',
    sort_order  INT          NOT NULL DEFAULT 0 COMMENT '排序值',
    is_show     TINYINT      NOT NULL DEFAULT 1 COMMENT '是否显示在首页/分类Tab：1是 0否',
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

-- -------------------------------------------------
-- t_product：商品
-- -------------------------------------------------
DROP TABLE IF EXISTS t_product;
CREATE TABLE t_product
(
    id          BIGINT         NOT NULL AUTO_INCREMENT COMMENT '主键ID',
    name        VARCHAR(128)   NOT NULL DEFAULT '' COMMENT '商品名称',
    price       DECIMAL(10,2)  NOT NULL DEFAULT 0.00 COMMENT '价格',
    description VARCHAR(255)   NOT NULL DEFAULT '' COMMENT '商品描述',
    stock       INT            NOT NULL DEFAULT 0 COMMENT '库存',
    sales       INT            NOT NULL DEFAULT 0 COMMENT '销量',
    main_image  VARCHAR(500)   NOT NULL DEFAULT '' COMMENT '主图URL',
    images      TEXT           COMMENT '商品图片列表（JSON数组）',
    category_id BIGINT         DEFAULT NULL COMMENT '所属分类ID（NULL表示全品类）',
    sort_order  INT            NOT NULL DEFAULT 0 COMMENT '排序值（越小越靠前）',
    status      TINYINT        NOT NULL DEFAULT 1 COMMENT '状态：1上架 0下架',
    create_time DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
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
