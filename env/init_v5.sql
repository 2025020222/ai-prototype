-- V5 数据库迁移：分类管理新增描述字段 + 支持删除检查
ALTER TABLE t_category ADD COLUMN description VARCHAR(255) DEFAULT '' COMMENT 'category description' AFTER icon;
