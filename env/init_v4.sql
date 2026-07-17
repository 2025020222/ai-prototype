-- ==========================================
-- V4 数据库迁移：B端商品管理新增字段
-- 依赖：t_product 表已由 init_v2.sql 创建
-- ==========================================

-- 新增商品重量、单位、虚拟销量、库存预警阈值、详情、备注
ALTER TABLE t_product
  ADD COLUMN weight        DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '商品重量' AFTER stock,
  ADD COLUMN unit          VARCHAR(16)    NOT NULL DEFAULT 'kg'  COMMENT '单位(kg/g/斤)' AFTER weight,
  ADD COLUMN virtual_sales INT            NOT NULL DEFAULT 0     COMMENT '虚拟销量（运营可配）' AFTER sales,
  ADD COLUMN warning       INT            NOT NULL DEFAULT 0     COMMENT '库存预警阈值' AFTER stock,
  ADD COLUMN detail        TEXT           COMMENT '商品详情（富文本）' AFTER images,
  ADD COLUMN remark        VARCHAR(500)   DEFAULT ''             COMMENT '商家备注（仅管理员可见）' AFTER detail;
