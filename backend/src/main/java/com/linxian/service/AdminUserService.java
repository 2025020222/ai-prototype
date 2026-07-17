package com.linxian.service;

import com.linxian.dto.AdminLoginRequest;
import com.linxian.dto.ChangePasswordRequest;
import com.linxian.vo.AdminInfoVO;
import com.linxian.vo.AdminLoginVO;

public interface AdminUserService {
    /** 管理员登录 */
    AdminLoginVO login(AdminLoginRequest req);

    /** 修改密码（从 JWT 中获取当前管理员 ID） */
    void changePassword(Long userId, ChangePasswordRequest req);

    /** 获取当前管理员信息 */
    AdminInfoVO getCurrentAdmin(Long userId);
}
