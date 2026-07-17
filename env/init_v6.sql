-- =============================================
-- v6 迁移：商品表新增商品详情副文本字段
-- =============================================
USE linxian;

ALTER TABLE t_product
    ADD COLUMN sub_detail VARCHAR(500) NOT NULL DEFAULT '' COMMENT '商品详情副文本（辅助描述：产品参数/食用方法/储存建议等，C端可见）' AFTER detail;
