package com.linxian.service.impl;

import cn.hutool.crypto.digest.BCrypt;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.linxian.dto.*;
import com.linxian.entity.UserEntity;
import com.linxian.mapper.UserMapper;
import com.linxian.service.UserService;
import com.linxian.util.JwtUtil;
import com.linxian.vo.UserVO;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    @Override
    @Transactional
    public UserVO register(RegisterRequest req) {
        // 检查两次密码一致性
        if (!req.getPassword().equals(req.getConfirmPassword())) {
            throw new IllegalArgumentException("两次密码输入不一致");
        }

        // 检查账号是否已存在
        Long count = userMapper.selectCount(
                new LambdaQueryWrapper<UserEntity>().eq(UserEntity::getAccount, req.getAccount()));
        if (count > 0) {
            throw new IllegalArgumentException("该账号已注册，请直接登录");
        }

        // 创建用户
        UserEntity user = new UserEntity();
        user.setAccount(req.getAccount());
        user.setPassword(BCrypt.hashpw(req.getPassword()));
        user.setNickname("邻鲜用户" + req.getAccount().replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2"));
        user.setAvatar("");
        user.setGender(0);
        user.setRealName("");
        user.setPhone("");
        user.setBalance(BigDecimal.ZERO);
        user.setRole("CONSUMER");
        user.setStatus(1);
        user.setLastLoginAt(LocalDateTime.now());
        userMapper.insert(user);

        String token = jwtUtil.generateToken(user.getId(), user.getAccount());
        return buildUserVO(user, token);
    }

    @Override
    public UserVO login(LoginRequest req) {
        UserEntity user = userMapper.selectOne(
                new LambdaQueryWrapper<UserEntity>()
                        .eq(UserEntity::getAccount, req.getAccount())
                        .eq(UserEntity::getRole, "CONSUMER"));

        if (user == null || !BCrypt.checkpw(req.getPassword(), user.getPassword())) {
            throw new IllegalArgumentException("账号或密码错误");
        }

        if (user.getStatus() == 0) {
            throw new IllegalArgumentException("该账号已被禁用");
        }

        // 更新最后登录时间
        user.setLastLoginAt(LocalDateTime.now());
        userMapper.updateById(user);

        String token = jwtUtil.generateToken(user.getId(), user.getAccount());
        return buildUserVO(user, token);
    }

    @Override
    public UserVO getProfile(Long userId) {
        UserEntity user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        return buildUserVO(user, null);
    }

    @Override
    public UserVO updateProfile(Long userId, UpdateProfileRequest req) {
        UserEntity user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if (req.getNickname() != null && !req.getNickname().trim().isEmpty()) {
            user.setNickname(req.getNickname().trim());
        }
        if (req.getGender() != null
                && (req.getGender() == 0 || req.getGender() == 1 || req.getGender() == 2)) {
            user.setGender(req.getGender());
        }
        userMapper.updateById(user);
        return buildUserVO(user, null);
    }

    @Override
    public UserVO bind(Long userId, BindRequest req) {
        UserEntity user = userMapper.selectById(userId);
        if (user == null) {
            throw new IllegalArgumentException("用户不存在");
        }
        if ("realName".equals(req.getType())) {
            user.setRealName(req.getValue().trim());
        } else if ("phone".equals(req.getType())) {
            user.setPhone(req.getValue().trim());
        }
        userMapper.updateById(user);
        return buildUserVO(user, null);
    }

    @Override
    public boolean checkToken(Long userId) {
        return userMapper.selectById(userId) != null;
    }

    private UserVO buildUserVO(UserEntity user, String token) {
        String phoneMask = "";
        Boolean phoneBound = false;
        if (user.getPhone() != null && !user.getPhone().isEmpty()) {
            phoneBound = true;
            phoneMask = user.getPhone().replaceAll("(\\d{3})\\d{4}(\\d{4})", "$1****$2");
        }

        return UserVO.builder()
                .userId(user.getId())
                .account(user.getAccount())
                .nickname(user.getNickname())
                .avatar(user.getAvatar())
                .gender(user.getGender())
                .realName(user.getRealName())
                .phoneBound(phoneBound)
                .phoneMask(phoneMask)
                .balance(user.getBalance())
                .token(token)
                .expireAt(token != null ? jwtUtil.getExpireAt(token).toString() : null)
                .build();
    }
}
