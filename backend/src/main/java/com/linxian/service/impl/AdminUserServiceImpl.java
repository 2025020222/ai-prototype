package com.linxian.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.linxian.dto.AdminLoginRequest;
import com.linxian.dto.ChangePasswordRequest;
import com.linxian.entity.UserEntity;
import com.linxian.mapper.UserMapper;
import com.linxian.service.AdminUserService;
import com.linxian.util.JwtUtil;
import com.linxian.vo.AdminInfoVO;
import com.linxian.vo.AdminLoginVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Propagation;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;

@Slf4j
@Service
@RequiredArgsConstructor
public class AdminUserServiceImpl implements AdminUserService {

    private static final int MAX_FAIL_COUNT = 5;
    private static final int LOCK_MINUTES = 15;

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional(noRollbackFor = {IllegalArgumentException.class})
    public AdminLoginVO login(AdminLoginRequest req) {
        // 1. 查询管理员账号
        UserEntity user = userMapper.selectOne(
                new LambdaQueryWrapper<UserEntity>()
                        .eq(UserEntity::getAccount, req.getAccount().trim()));

        // 2. 账号不存在或非管理员
        if (user == null || !"ADMIN".equals(user.getRole())) {
            throw new IllegalArgumentException("账号或密码错误");
        }

        // 3. 账号被禁用
        if (user.getStatus() == null || user.getStatus() == 0) {
            throw new IllegalArgumentException("该账号已被禁用，请联系系统管理员");
        }

        // 4. 检查锁定状态
        LocalDateTime now = LocalDateTime.now();
        if (user.getLockedUntil() != null) {
            if (user.getLockedUntil().isAfter(now)) {
                // 仍在锁定中
                long remainingSeconds = ChronoUnit.SECONDS.between(now, user.getLockedUntil());
                long minutes = remainingSeconds / 60;
                long seconds = remainingSeconds % 60;
                String timeStr = minutes > 0
                        ? minutes + " 分 " + seconds + " 秒"
                        : seconds + " 秒";
                throw new LockedException(
                        "账号已被锁定，请 " + timeStr + " 后再试",
                        user.getLockedUntil());
            } else {
                // 锁定已过期，重置锁定状态
                user.setLockedUntil(null);
                user.setLoginFailCount(0);
                userMapper.updateById(user);
            }
        }

        // 5. 校验密码
        if (!BCrypt.checkpw(req.getPassword(), user.getPassword())) {
            // 密码错误：增加失败计数
            int failCount = (user.getLoginFailCount() == null ? 0 : user.getLoginFailCount()) + 1;
            user.setLoginFailCount(failCount);

            if (failCount >= MAX_FAIL_COUNT) {
                user.setLockedUntil(now.plusMinutes(LOCK_MINUTES));
                userMapper.updateById(user);
                throw new LockedException(
                        "账号已被锁定，请 15 分钟后再试",
                        user.getLockedUntil());
            }

            userMapper.updateById(user);
            int remaining = MAX_FAIL_COUNT - failCount;
            throw new IllegalArgumentException("账号或密码错误，还剩 " + remaining + " 次尝试机会");
        }

        // 6. 登录成功：重置失败计数，更新登录时间
        user.setLoginFailCount(0);
        user.setLockedUntil(null);
        user.setLastLoginAt(now);
        userMapper.updateById(user);

        // 7. 签发 B 端 JWT（含 role=ADMIN，2小时有效）
        String token = jwtUtil.generateToken(user.getId(), user.getAccount(), "ADMIN");
        String expireAt = jwtUtil.getExpireAt(token).toString();

        AdminInfoVO adminInfo = AdminInfoVO.builder()
                .userId(user.getId())
                .account(user.getAccount())
                .nickname(user.getNickname())
                .role("ADMIN")
                .build();

        return AdminLoginVO.builder()
                .token(token)
                .adminInfo(adminInfo)
                .expireAt(expireAt)
                .build();
    }

    @Override
    @Transactional
    public void changePassword(Long userId, ChangePasswordRequest req) {
        UserEntity user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("管理员不存在");
        }

        // 1. 校验原密码
        if (!BCrypt.checkpw(req.getOldPassword(), user.getPassword())) {
            throw new IllegalArgumentException("原密码不正确");
        }

        // 2. 校验两次输入一致
        if (!req.getNewPassword().equals(req.getConfirmPassword())) {
            throw new IllegalArgumentException("两次输入的新密码不一致");
        }

        // 3. 校验新密码与旧密码不同
        if (BCrypt.checkpw(req.getNewPassword(), user.getPassword())) {
            throw new IllegalArgumentException("新密码不能与旧密码相同");
        }

        // 4. 更新密码
        user.setPassword(BCrypt.hashpw(req.getNewPassword()));
        user.setPasswordUpdatedAt(LocalDateTime.now());
        userMapper.updateById(user);

        log.info("管理员 {} (ID={}) 密码修改成功", user.getAccount(), userId);
    }

    @Override
    public AdminInfoVO getCurrentAdmin(Long userId) {
        UserEntity user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("管理员不存在");
        }
        return AdminInfoVO.builder()
                .userId(user.getId())
                .account(user.getAccount())
                .nickname(user.getNickname())
                .role(user.getRole())
                .build();
    }

    /**
     * 账号锁定异常，携带 lockedUntil 用于前端倒计时
     */
    public static class LockedException extends IllegalArgumentException {
        private final LocalDateTime lockedUntil;

        public LockedException(String message, LocalDateTime lockedUntil) {
            super(message);
            this.lockedUntil = lockedUntil;
        }

        public LocalDateTime getLockedUntil() {
            return lockedUntil;
        }
    }
}
