-- ============================================================
-- B端账号管理 - 数据库迁移脚本
-- 说明：为 t_user 新增登录锁定相关字段 + 预设管理员账号
-- 执行前请确认数据库连接信息正确
-- ============================================================

USE linxian;

-- 1. t_user 新增 3 列
ALTER TABLE t_user
  ADD COLUMN login_fail_count  INT       NOT NULL DEFAULT 0  COMMENT '登录失败计数，成功后归零' AFTER login_ip,
  ADD COLUMN locked_until      DATETIME  DEFAULT NULL        COMMENT '锁定截止时间，NULL 表示未锁定' AFTER login_fail_count,
  ADD COLUMN password_updated_at DATETIME DEFAULT NULL       COMMENT '密码最近修改时间' AFTER locked_until;

-- 2. 预设管理员账号（密码: admin123，BCrypt 加密）
-- 如果管理员已存在则更新角色为 ADMIN
INSERT INTO t_user (account, password, nickname, role, status, create_time)
VALUES ('admin', '$2a$10$P0gPfnkeCfi0N6fcEfZbGOgetU86THFoo9M29v7.SvaiDZ/mQMAO.', '陈姐', 'ADMIN', 1, NOW())
ON DUPLICATE KEY UPDATE role = 'ADMIN';
