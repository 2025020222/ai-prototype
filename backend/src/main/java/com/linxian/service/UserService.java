package com.linxian.service;

import com.linxian.dto.*;
import com.linxian.vo.UserVO;

public interface UserService {
    UserVO register(RegisterRequest req);
    UserVO login(LoginRequest req);
    UserVO getProfile(Long userId);
    UserVO updateProfile(Long userId, UpdateProfileRequest req);
    UserVO bind(Long userId, BindRequest req);
    boolean checkToken(Long userId);
}
