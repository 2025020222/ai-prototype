-- =============================================
-- 数据库初始化脚本（仅用于连通性验证 Demo）
-- v1.0 正式业务表将在后续版本中创建
-- =============================================

-- 确保使用 linxian 库
USE linxian;

-- -------------------------------------------------
-- t_demo：连通性验证表（后续可删除或替换）
-- -------------------------------------------------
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

-- 插入几条种子数据
INSERT INTO t_demo (name, description) VALUES
    ('邻鲜优选', '前端→后端→数据库全链路连通验证成功！'),
    ('MySQL 8.0', '关系数据库连接正常'),
    ('Spring Boot 2.7', '后端服务启动正常'),
    ('Vue 3 前端', '前后端分离架构验证通过');
