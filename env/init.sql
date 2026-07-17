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

-- -------------------------------------------------
-- t_user：C端消费者用户表
-- -------------------------------------------------
DROP TABLE IF EXISTS t_user;
CREATE TABLE t_user
(
    id           BIGINT         NOT NULL AUTO_INCREMENT COMMENT '用户ID',
    account      VARCHAR(32)    NOT NULL DEFAULT '' COMMENT '登录账号（手机号）',
    password     VARCHAR(128)   NOT NULL DEFAULT '' COMMENT '密码（BCrypt加密）',
    nickname     VARCHAR(64)    NOT NULL DEFAULT '' COMMENT '昵称',
    avatar       VARCHAR(255)   NOT NULL DEFAULT '' COMMENT '头像URL',
    gender       TINYINT        NOT NULL DEFAULT 0 COMMENT '性别：0未知 1男 2女',
    real_name    VARCHAR(32)    NOT NULL DEFAULT '' COMMENT '真实姓名',
    phone        VARCHAR(32)    NOT NULL DEFAULT '' COMMENT '手机号',
    balance      DECIMAL(12,2)  NOT NULL DEFAULT 0.00 COMMENT '账户余额',
    role         VARCHAR(20)    NOT NULL DEFAULT 'CONSUMER' COMMENT '角色：CONSUMER/ADMIN/VERIFIER',
    status       TINYINT        NOT NULL DEFAULT 1 COMMENT '状态：1正常 0禁用',
    last_login_at DATETIME      DEFAULT NULL COMMENT '最后登录时间',
    login_ip     VARCHAR(64)    NOT NULL DEFAULT '' COMMENT '最后登录IP',
    login_fail_count INT        NOT NULL DEFAULT 0 COMMENT '登录失败计数，成功后归零',
    locked_until DATETIME       DEFAULT NULL COMMENT '锁定截止时间，NULL表示未锁定',
    password_updated_at DATETIME DEFAULT NULL COMMENT '密码最近修改时间',
    create_time  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    update_time  DATETIME       NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    PRIMARY KEY (id),
    UNIQUE KEY uk_account (account)
) ENGINE = InnoDB
  DEFAULT CHARSET = utf8mb4
  COLLATE = utf8mb4_unicode_ci COMMENT ='C端消费者用户表';

-- -------------------------------------------------
-- 预设管理员账号（BCrypt("admin123")）
-- 密码：admin123
-- -------------------------------------------------
INSERT INTO t_user (account, password, nickname, role, status, create_time)
VALUES ('admin', '$2a$10$P0gPfnkeCfi0N6fcEfZbGOgetU86THFoo9M29v7.SvaiDZ/mQMAO.', '陈姐', 'ADMIN', 1, NOW())
ON DUPLICATE KEY UPDATE role = 'ADMIN';
