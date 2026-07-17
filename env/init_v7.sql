-- =============================================
-- v7 迁移：t_order 扩展 — B端订单管理所需字段
-- 说明：新增收货人/物流/核销/退款/previousStatus/软删除共17列 + 2索引
-- 注意：本脚本仅需执行一次，重复执行会报列已存在错误
-- =============================================
USE linxian;

-- 收货人信息（C端下单时写入）
ALTER TABLE t_order
  ADD COLUMN receiver_name    VARCHAR(32)   NOT NULL DEFAULT ''    COMMENT '收货人姓名' AFTER user_id,
  ADD COLUMN receiver_phone   VARCHAR(32)   NOT NULL DEFAULT ''    COMMENT '收货人手机号' AFTER receiver_name,
  ADD COLUMN address          VARCHAR(255)  NOT NULL DEFAULT ''    COMMENT '收货地址' AFTER receiver_phone,
  ADD COLUMN pickup_store     VARCHAR(128)  NOT NULL DEFAULT ''    COMMENT '取货门店（自提场景）' AFTER address;

-- 发货信息（B端标记发货时写入）
ALTER TABLE t_order
  ADD COLUMN logistics_no        VARCHAR(64)   NOT NULL DEFAULT '' COMMENT '物流单号' AFTER delivery_type,
  ADD COLUMN logistics_company   VARCHAR(64)   NOT NULL DEFAULT '' COMMENT '物流公司' AFTER logistics_no,
  ADD COLUMN ship_time           DATETIME      DEFAULT NULL        COMMENT '发货时间' AFTER logistics_company;

-- 核销信息（B端核销时写入）
ALTER TABLE t_order
  ADD COLUMN verifier_id         BIGINT        DEFAULT NULL        COMMENT '核销人ID' AFTER ship_time,
  ADD COLUMN verify_time         DATETIME      DEFAULT NULL        COMMENT '核销时间' AFTER verifier_id;

-- 退款信息（C端发起退款 + B端审核时写入）
ALTER TABLE t_order
  ADD COLUMN refund_reason         VARCHAR(255)  NOT NULL DEFAULT '' COMMENT '退款原因（用户填写）' AFTER verify_time,
  ADD COLUMN refund_reject_reason  VARCHAR(255)  NOT NULL DEFAULT '' COMMENT '驳回退款原因（管理员填写）' AFTER refund_reason,
  ADD COLUMN refund_time           DATETIME      DEFAULT NULL        COMMENT '退款处理时间' AFTER refund_reject_reason,
  ADD COLUMN refund_operator_id    BIGINT        DEFAULT NULL        COMMENT '退款审核人ID' AFTER refund_time;

-- 退款前状态（驳回退款时恢复到该状态）
ALTER TABLE t_order
  ADD COLUMN previous_status       VARCHAR(20)   NOT NULL DEFAULT '' COMMENT '退款前状态（驳回时恢复）' AFTER refund_operator_id;

-- 软删除标记
ALTER TABLE t_order
  ADD COLUMN deleted               TINYINT       NOT NULL DEFAULT 0  COMMENT '软删除标记：0正常 1已删除' AFTER previous_status;

-- 新增索引
ALTER TABLE t_order
  ADD INDEX idx_deleted_status (deleted, status),
  ADD INDEX idx_receiver_name (receiver_name);
